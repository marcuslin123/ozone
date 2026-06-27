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

import java.util.Collections;
import java.util.Map;
import org.apache.hadoop.ozone.audit.AuditAction;
import org.apache.hadoop.ozone.audit.OMAction;
import org.apache.hadoop.ozone.om.OMMetrics;
import org.apache.hadoop.ozone.om.helpers.BucketLayout;
import org.apache.hadoop.ozone.om.helpers.OmKeyInfo;
import org.apache.hadoop.ozone.om.response.OMClientResponse;
import org.apache.hadoop.ozone.om.response.s3.tagging.S3DeleteObjectTaggingResponse;
import org.apache.hadoop.ozone.om.response.s3.tagging.S3DeleteObjectTaggingResponseWithFSO;
import org.apache.hadoop.ozone.protocol.proto.OzoneManagerProtocolProtos.DeleteObjectTaggingResponse;
import org.apache.hadoop.ozone.protocol.proto.OzoneManagerProtocolProtos.KeyArgs;
import org.apache.hadoop.ozone.protocol.proto.OzoneManagerProtocolProtos.OMRequest;
import org.apache.hadoop.ozone.protocol.proto.OzoneManagerProtocolProtos.OMResponse;

/**
 * Handles delete object tagging request.
 */
public class S3DeleteObjectTaggingRequest extends S3ObjectTaggingRequest {

  public S3DeleteObjectTaggingRequest(OMRequest omRequest, BucketLayout bucketLayout) {
    super(omRequest, bucketLayout);
  }

  @Override
  protected KeyArgs getTaggingKeyArgs(OMRequest request) {
    return request.getDeleteObjectTaggingRequest().getKeyArgs();
  }

  @Override
  protected OMRequest.Builder setResolvedKeyArgs(
      OMRequest.Builder builder, KeyArgs resolvedArgs) {
    return builder.setDeleteObjectTaggingRequest(
        getOmRequest().getDeleteObjectTaggingRequest().toBuilder()
            .setKeyArgs(resolvedArgs));
  }

  @Override
  protected Map<String, String> getUpdatedTags(KeyArgs keyArgs) {
    return Collections.emptyMap();
  }

  @Override
  protected OMResponse.Builder setTaggingResponse(OMResponse.Builder builder) {
    return builder.setDeleteObjectTaggingResponse(
        DeleteObjectTaggingResponse.newBuilder());
  }

  @Override
  protected OMClientResponse createSuccessResponse(
      OMResponse response, OmKeyInfo omKeyInfo) {
    return new S3DeleteObjectTaggingResponse(response, omKeyInfo);
  }

  @Override
  protected OMClientResponse createErrorResponse(
      OMResponse response, BucketLayout bucketLayout) {
    return new S3DeleteObjectTaggingResponse(response, bucketLayout);
  }

  @Override
  protected OMClientResponse createFSOSuccessResponse(
      OMResponse response, OmKeyInfo omKeyInfo,
      long volumeId, long bucketId) {
    return new S3DeleteObjectTaggingResponseWithFSO(
        response, omKeyInfo, volumeId, bucketId);
  }

  @Override
  protected OMClientResponse createFSOErrorResponse(
      OMResponse response, BucketLayout bucketLayout) {
    return new S3DeleteObjectTaggingResponseWithFSO(response, bucketLayout);
  }

  @Override
  protected void incrementMetrics(OMMetrics metrics) {
    metrics.incNumDeleteObjectTagging();
  }

  @Override
  protected void incrementFailMetrics(OMMetrics metrics) {
    metrics.incNumDeleteObjectTaggingFails();
  }

  @Override
  protected AuditAction getAuditAction() {
    return OMAction.DELETE_OBJECT_TAGGING;
  }

  @Override
  protected String getOperationName() {
    return "Delete object tagging";
  }
}
