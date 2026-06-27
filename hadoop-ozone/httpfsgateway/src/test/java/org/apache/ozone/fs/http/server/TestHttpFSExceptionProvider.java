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

package org.apache.ozone.fs.http.server;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.FileNotFoundException;
import java.io.IOException;
import javax.ws.rs.core.Response;
import org.apache.ozone.lib.service.FileSystemAccessException;
import org.apache.ozone.lib.wsrs.ExceptionProvider;
import org.junit.jupiter.api.Test;

/**
 * Tests for HttpFSExceptionProvider and ExceptionProvider.
 */
public class TestHttpFSExceptionProvider {

  @Test
  public void testSecurityException() {
    HttpFSExceptionProvider provider = new HttpFSExceptionProvider();
    Response response = provider.toResponse(new SecurityException("denied"));
    assertThat(response.getStatus()).isEqualTo(Response.Status.UNAUTHORIZED.getStatusCode());
  }

  @Test
  public void testFileNotFoundException() {
    HttpFSExceptionProvider provider = new HttpFSExceptionProvider();
    Response response = provider.toResponse(new FileNotFoundException("missing"));
    assertThat(response.getStatus()).isEqualTo(Response.Status.NOT_FOUND.getStatusCode());
  }

  @Test
  public void testIOException() {
    HttpFSExceptionProvider provider = new HttpFSExceptionProvider();
    Response response = provider.toResponse(new IOException("io error"));
    assertThat(response.getStatus()).isEqualTo(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());
  }

  @Test
  public void testUnsupportedOperationException() {
    HttpFSExceptionProvider provider = new HttpFSExceptionProvider();
    Response response = provider.toResponse(new UnsupportedOperationException("not supported"));
    assertThat(response.getStatus()).isEqualTo(Response.Status.BAD_REQUEST.getStatusCode());
  }

  @Test
  public void testIllegalArgumentException() {
    HttpFSExceptionProvider provider = new HttpFSExceptionProvider();
    Response response = provider.toResponse(new IllegalArgumentException("bad arg"));
    assertThat(response.getStatus()).isEqualTo(Response.Status.BAD_REQUEST.getStatusCode());
  }

  @Test
  public void testGenericException() {
    HttpFSExceptionProvider provider = new HttpFSExceptionProvider();
    Response response = provider.toResponse(new RuntimeException("unexpected"));
    assertThat(response.getStatus()).isEqualTo(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());
  }

  @Test
  public void testFileSystemAccessExceptionUnwrapsToFileNotFound() {
    HttpFSExceptionProvider provider = new HttpFSExceptionProvider();
    FileSystemAccessException fsae = new FileSystemAccessException(
        FileSystemAccessException.ERROR.H08, new FileNotFoundException("missing"));
    Response response = provider.toResponse(fsae);
    assertThat(response.getStatus()).isEqualTo(Response.Status.NOT_FOUND.getStatusCode());
  }

  @Test
  public void testBaseExceptionProvider() {
    ExceptionProvider provider = new ExceptionProvider();
    Response response = provider.toResponse(new RuntimeException("test"));
    assertThat(response.getStatus()).isEqualTo(Response.Status.BAD_REQUEST.getStatusCode());
  }

  @Test
  public void testGetOneLineMessage() {
    TestableExceptionProvider provider = new TestableExceptionProvider();
    String message = provider.extractOneLineMessage(new RuntimeException("line1\nline2"));
    assertThat(message).isEqualTo("line1");
  }

  @Test
  public void testGetOneLineMessageNull() {
    TestableExceptionProvider provider = new TestableExceptionProvider();
    String message = provider.extractOneLineMessage(new RuntimeException((String) null));
    assertThat(message).isNull();
  }

  private static class TestableExceptionProvider extends ExceptionProvider {
    String extractOneLineMessage(Throwable throwable) {
      return getOneLineMessage(throwable);
    }
  }
}
