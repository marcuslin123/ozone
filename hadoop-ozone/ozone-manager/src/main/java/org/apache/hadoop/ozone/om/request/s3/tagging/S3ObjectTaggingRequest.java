/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements. See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.hadoop.ozone.om.request.s3.tagging;

import static org.apache.hadoop.ozone.om.exceptions.OMException.ResultCodes.KEY_NOT_FOUND;
import static org.apache.hadoop.ozone.om.lock.OzoneManagerLock.LeveledResource.BUCKET_LOCK;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import org.apache.hadoop.hdds.utils.db.cache.CacheKey;
import org.apache.hadoop.hdds.utils.db.cache.CacheValue;
import org.apache.hadoop.ozone.audit.AuditAction;
import org.apache.hadoop.ozone.om.OMMetadataManager;
import org.apache.hadoop.ozone.om.OMMetrics;
import org.apache.hadoop.ozone.om.OzoneManager;
import org.apache.hadoop.ozone.om.exceptions.OMException;
import org.apache.hadoop.ozone.om.exceptions.OMException.ResultCodes;
import org.apache.hadoop.ozone.om.execution.flowcontrol.ExecutionContext;
import org.apache.hadoop.ozone.om.helpers.BucketLayout;
import org.apache.hadoop.ozone.om.helpers.OmKeyInfo;
import org.apache.hadoop.ozone.om.helpers.OzoneFSUtils;
import org.apache.hadoop.ozone.om.helpers.OzoneFileStatus;
import org.apache.hadoop.ozone.om.request.OMClientRequestUtils;
import org.apache.hadoop.ozone.om.request.file.OMFileRequest;
import org.apache.hadoop.ozone.om.request.key.OMKeyRequest;
import org.apache.hadoop.ozone.om.request.util.OmResponseUtil;
import org.apache.hadoop.ozone.om.response.OMClientResponse;
import org.apache.hadoop.ozone.protocol.proto.OzoneManagerProtocolProtos.KeyArgs;
import org.apache.hadoop.ozone.protocol.proto.OzoneManagerProtocolProtos.OMRequest;
import org.apache.hadoop.ozone.protocol.proto.OzoneManagerProtocolProtos.OMResponse;
import org.apache.hadoop.ozone.security.acl.IAccessAuthorizer.ACLType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Abstract base for S3 object tagging requests (put/delete).
 * Consolidates the shared preExecute, validateAndUpdateCache (OBS),
 * and validateAndUpdateCacheFSO flows.
 */
public abstract class S3ObjectTaggingRequest extends OMKeyRequest {

  private static final Logger LOG =
      LoggerFactory.getLogger(S3ObjectTaggingRequest.class);

  protected S3ObjectTaggingRequest(OMRequest omRequest, BucketLayout bucketLayout) {
    super(omRequest, bucketLayout);
  }

  // ------------------------------------------------------------------
  // Abstract hooks — each concrete subclass supplies these
  // ------------------------------------------------------------------

  /** Extract {@link KeyArgs} from the operation-specific proto request. */
  protected abstract KeyArgs getTaggingKeyArgs(OMRequest request);

  /** Put the resolved {@link KeyArgs} back into the request builder. */
  protected abstract OMRequest.Builder setResolvedKeyArgs(
      OMRequest.Builder builder, KeyArgs resolvedArgs);

  /** Return the new tag map (non-empty for put, empty for delete). */
  protected abstract Map<String, String> getUpdatedTags(KeyArgs keyArgs);

  /** Set the operation-specific response field on the OMResponse builder. */
  protected abstract OMResponse.Builder setTaggingResponse(OMResponse.Builder builder);

  /** Build a success response for OBS layout. */
  protected abstract OMClientResponse createSuccessResponse(OMResponse response, OmKeyInfo omKeyInfo);

  /** Build an error response for OBS layout. */
  protected abstract OMClientResponse createErrorResponse(OMResponse response, BucketLayout bucketLayout);

  /** Build a success response for FSO layout. */
  protected abstract OMClientResponse createFSOSuccessResponse(
      OMResponse response, OmKeyInfo omKeyInfo, long volumeId, long bucketId);

  /** Build an error response for FSO layout. */
  protected abstract OMClientResponse createFSOErrorResponse(OMResponse response, BucketLayout bucketLayout);

  /** Increment the operation counter (e.g. incNumPutObjectTagging). */
  protected abstract void incrementMetrics(OMMetrics metrics);

  /** Increment the failure counter (e.g. incNumPutObjectTaggingFails). */
  protected abstract void incrementFailMetrics(OMMetrics metrics);

  /** Return the audit action for this operation. */
  protected abstract AuditAction getAuditAction();

  /** Human-readable name used in log messages. */
  protected abstract String getOperationName();

  // ------------------------------------------------------------------
  // Common preExecute
  // ------------------------------------------------------------------

  @Override
  public OMRequest preExecute(OzoneManager ozoneManager) throws IOException {
    OMRequest preExecRequest = super.preExecute(ozoneManager);
    KeyArgs keyArgs = getTaggingKeyArgs(preExecRequest);
    Objects.requireNonNull(keyArgs, "tagging keyArgs == null");

    String keyPath = keyArgs.getKeyName();
    keyPath = validateAndNormalizeKey(
        ozoneManager.getEnableFileSystemPaths(), keyPath, getBucketLayout());

    KeyArgs.Builder newKeyArgs = keyArgs.toBuilder().setKeyName(keyPath);

    KeyArgs resolvedArgs = resolveBucketAndCheckKeyAcls(
        newKeyArgs.build(), ozoneManager, ACLType.WRITE);

    return setResolvedKeyArgs(
        getOmRequest().toBuilder().setUserInfo(getUserInfo()), resolvedArgs)
        .build();
  }

  // ------------------------------------------------------------------
  // Common OBS validateAndUpdateCache
  // ------------------------------------------------------------------

  @Override
  public OMClientResponse validateAndUpdateCache(
      OzoneManager ozoneManager, ExecutionContext context) {
    final long trxnLogIndex = context.getIndex();

    KeyArgs keyArgs = getTaggingKeyArgs(getOmRequest());
    String volumeName = keyArgs.getVolumeName();
    String bucketName = keyArgs.getBucketName();
    String keyName = keyArgs.getKeyName();

    OMMetrics omMetrics = ozoneManager.getMetrics();
    incrementMetrics(omMetrics);

    Map<String, String> auditMap = buildKeyArgsAuditMap(keyArgs);
    OMResponse.Builder omResponse =
        OmResponseUtil.getOMResponseBuilder(getOmRequest());

    OMMetadataManager omMetadataManager = ozoneManager.getMetadataManager();
    boolean acquiredLock = false;
    OMClientResponse omClientResponse = null;
    IOException exception = null;
    Result result = null;
    try {
      mergeOmLockDetails(omMetadataManager.getLock()
          .acquireWriteLock(BUCKET_LOCK, volumeName, bucketName));
      acquiredLock = getOmLockDetails().isLockAcquired();

      validateBucketAndVolume(omMetadataManager, volumeName, bucketName);

      String dbOzoneKey =
          omMetadataManager.getOzoneKey(volumeName, bucketName, keyName);

      OmKeyInfo omKeyInfo =
          omMetadataManager.getKeyTable(getBucketLayout()).get(dbOzoneKey);
      if (omKeyInfo == null) {
        throw new OMException("Key not found", KEY_NOT_FOUND);
      }

      omKeyInfo = omKeyInfo.toBuilder()
          .setTags(getUpdatedTags(keyArgs))
          .setUpdateID(trxnLogIndex)
          .build();

      omMetadataManager.getKeyTable(getBucketLayout()).addCacheEntry(
          new CacheKey<>(dbOzoneKey),
          CacheValue.get(trxnLogIndex, omKeyInfo));

      omClientResponse = createSuccessResponse(
          setTaggingResponse(omResponse).build(), omKeyInfo);
      result = Result.SUCCESS;
    } catch (IOException ex) {
      result = Result.FAILURE;
      exception = ex;
      omClientResponse = createErrorResponse(
          createErrorOMResponse(omResponse, exception), getBucketLayout());
    } finally {
      if (acquiredLock) {
        mergeOmLockDetails(omMetadataManager.getLock()
            .releaseWriteLock(BUCKET_LOCK, volumeName, bucketName));
      }
      if (omClientResponse != null) {
        omClientResponse.setOmLockDetails(getOmLockDetails());
      }
    }

    markForAudit(ozoneManager.getAuditLogger(), buildAuditMessage(
        getAuditAction(), auditMap, exception,
        getOmRequest().getUserInfo()));

    logResult(result, volumeName, bucketName, keyName, omMetrics, exception,
        true);

    return omClientResponse;
  }

  // ------------------------------------------------------------------
  // Common FSO validateAndUpdateCache (called by FSO subclasses)
  // ------------------------------------------------------------------

  protected OMClientResponse validateAndUpdateCacheFSO(
      OzoneManager ozoneManager, ExecutionContext context) {
    final long trxnLogIndex = context.getIndex();

    KeyArgs keyArgs = getTaggingKeyArgs(getOmRequest());
    String volumeName = keyArgs.getVolumeName();
    String bucketName = keyArgs.getBucketName();
    String keyName = keyArgs.getKeyName();

    OMMetrics omMetrics = ozoneManager.getMetrics();
    incrementMetrics(omMetrics);

    Map<String, String> auditMap = buildKeyArgsAuditMap(keyArgs);
    OMResponse.Builder omResponse =
        OmResponseUtil.getOMResponseBuilder(getOmRequest());

    OMMetadataManager omMetadataManager = ozoneManager.getMetadataManager();
    boolean acquiredLock = false;
    OMClientResponse omClientResponse = null;
    IOException exception = null;
    Result result = null;
    try {
      mergeOmLockDetails(omMetadataManager.getLock()
          .acquireWriteLock(BUCKET_LOCK, volumeName, bucketName));
      acquiredLock = getOmLockDetails().isLockAcquired();

      validateBucketAndVolume(omMetadataManager, volumeName, bucketName);

      OzoneFileStatus keyStatus = OMFileRequest.getOMKeyInfoIfExists(
          omMetadataManager, volumeName, bucketName, keyName, 0,
          ozoneManager.getDefaultReplicationConfig());

      if (keyStatus == null) {
        throw new OMException(
            "Key not found. Key: " + keyName, ResultCodes.KEY_NOT_FOUND);
      }

      if (keyStatus.isDirectory()) {
        throw new OMException(
            getOperationName()
                + " is not currently supported for FSO directory",
            ResultCodes.NOT_SUPPORTED_OPERATION);
      }

      OmKeyInfo omKeyInfo = keyStatus.getKeyInfo();
      omKeyInfo.setKeyName(OzoneFSUtils.getFileName(keyName));
      final long volumeId = omMetadataManager.getVolumeId(volumeName);
      final long bucketId =
          omMetadataManager.getBucketId(volumeName, bucketName);
      final String dbKey = omMetadataManager.getOzonePathKey(
          volumeId, bucketId,
          omKeyInfo.getParentObjectID(), omKeyInfo.getFileName());

      omKeyInfo = omKeyInfo.toBuilder()
          .setTags(getUpdatedTags(keyArgs))
          .setUpdateID(trxnLogIndex)
          .build();

      omMetadataManager.getKeyTable(getBucketLayout())
          .addCacheEntry(new CacheKey<>(dbKey),
              CacheValue.get(trxnLogIndex, omKeyInfo));

      omClientResponse = createFSOSuccessResponse(
          setTaggingResponse(omResponse).build(),
          omKeyInfo, volumeId, bucketId);
      result = Result.SUCCESS;
    } catch (IOException ex) {
      result = Result.FAILURE;
      exception = ex;
      omClientResponse = createFSOErrorResponse(
          createErrorOMResponse(omResponse, exception), getBucketLayout());
    } finally {
      if (acquiredLock) {
        mergeOmLockDetails(omMetadataManager.getLock()
            .releaseWriteLock(BUCKET_LOCK, volumeName, bucketName));
      }
      if (omClientResponse != null) {
        omClientResponse.setOmLockDetails(getOmLockDetails());
      }
    }

    logResult(result, volumeName, bucketName, keyName, omMetrics, exception,
        false);

    return omClientResponse;
  }

  // ------------------------------------------------------------------
  // Shared logging
  // ------------------------------------------------------------------

  private void logResult(Result result, String volumeName, String bucketName,
      String keyName, OMMetrics omMetrics, IOException exception,
      boolean checkShouldLog) {
    switch (result) {
    case SUCCESS:
      LOG.debug("{} success. Volume:{}, Bucket:{}, Key:{}.",
          getOperationName(), volumeName, bucketName, keyName);
      break;
    case FAILURE:
      incrementFailMetrics(omMetrics);
      if (!checkShouldLog
          || OMClientRequestUtils.shouldLogClientRequestFailure(exception)) {
        LOG.error("{} failed. Volume:{}, Bucket:{}, Key:{}.",
            getOperationName(), volumeName, bucketName, keyName, exception);
      }
      break;
    default:
      LOG.error("Unrecognized Result for {}: {}",
          getClass().getSimpleName(), getOmRequest());
    }
  }
}
