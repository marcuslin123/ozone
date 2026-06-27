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

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.PrintWriter;
import java.io.StringWriter;
import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.ozone.fs.http.HttpFSConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for CheckUploadContentTypeFilter.
 */
public class TestCheckUploadContentTypeFilter {

  private CheckUploadContentTypeFilter filter;
  private HttpServletRequest request;
  private HttpServletResponse response;
  private FilterChain chain;

  @BeforeEach
  public void setUp() {
    filter = new CheckUploadContentTypeFilter();
    request = mock(HttpServletRequest.class);
    response = mock(HttpServletResponse.class);
    chain = mock(FilterChain.class);
  }

  @Test
  public void testGetRequestPassesThrough() throws Exception {
    when(request.getMethod()).thenReturn("GET");
    filter.doFilter(request, response, chain);
    verify(chain).doFilter(request, response);
  }

  @Test
  public void testDeleteRequestPassesThrough() throws Exception {
    when(request.getMethod()).thenReturn("DELETE");
    filter.doFilter(request, response, chain);
    verify(chain).doFilter(request, response);
  }

  @Test
  public void testPutWithNonUploadOpPassesThrough() throws Exception {
    when(request.getMethod()).thenReturn("PUT");
    when(request.getParameter(HttpFSConstants.OP_PARAM)).thenReturn("MKDIRS");
    filter.doFilter(request, response, chain);
    verify(chain).doFilter(request, response);
  }

  @Test
  public void testPutCreateWithDataFalsePassesThrough() throws Exception {
    when(request.getMethod()).thenReturn("PUT");
    when(request.getParameter(HttpFSConstants.OP_PARAM)).thenReturn("CREATE");
    when(request.getParameter(HttpFSParametersProvider.DataParam.NAME)).thenReturn("false");
    filter.doFilter(request, response, chain);
    verify(chain).doFilter(request, response);
  }

  @Test
  public void testPutCreateWithDataTrueAndCorrectContentType() throws Exception {
    when(request.getMethod()).thenReturn("PUT");
    when(request.getParameter(HttpFSConstants.OP_PARAM)).thenReturn("CREATE");
    when(request.getParameter(HttpFSParametersProvider.DataParam.NAME)).thenReturn("true");
    when(request.getContentType()).thenReturn(HttpFSConstants.UPLOAD_CONTENT_TYPE);
    filter.doFilter(request, response, chain);
    verify(chain).doFilter(request, response);
  }

  @Test
  public void testPutCreateWithDataTrueAndWrongContentType() throws Exception {
    when(request.getMethod()).thenReturn("PUT");
    when(request.getParameter(HttpFSConstants.OP_PARAM)).thenReturn("CREATE");
    when(request.getParameter(HttpFSParametersProvider.DataParam.NAME)).thenReturn("true");
    when(request.getContentType()).thenReturn("text/plain");

    StringWriter sw = new StringWriter();
    PrintWriter pw = new PrintWriter(sw);
    when(response.getWriter()).thenReturn(pw);

    filter.doFilter(request, response, chain);

    verify(chain, never()).doFilter(request, response);
    verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
  }

  @Test
  public void testPostAppendWithDataTrueAndCorrectContentType() throws Exception {
    when(request.getMethod()).thenReturn("POST");
    when(request.getParameter(HttpFSConstants.OP_PARAM)).thenReturn("APPEND");
    when(request.getParameter(HttpFSParametersProvider.DataParam.NAME)).thenReturn("true");
    when(request.getContentType()).thenReturn(HttpFSConstants.UPLOAD_CONTENT_TYPE);
    filter.doFilter(request, response, chain);
    verify(chain).doFilter(request, response);
  }

  @Test
  public void testPostAppendWithDataTrueAndWrongContentType() throws Exception {
    when(request.getMethod()).thenReturn("POST");
    when(request.getParameter(HttpFSConstants.OP_PARAM)).thenReturn("APPEND");
    when(request.getParameter(HttpFSParametersProvider.DataParam.NAME)).thenReturn("true");
    when(request.getContentType()).thenReturn("text/plain");

    StringWriter sw = new StringWriter();
    PrintWriter pw = new PrintWriter(sw);
    when(response.getWriter()).thenReturn(pw);

    filter.doFilter(request, response, chain);

    verify(chain, never()).doFilter(request, response);
    verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
  }

  @Test
  public void testPutWithNullOpPassesThrough() throws Exception {
    when(request.getMethod()).thenReturn("PUT");
    when(request.getParameter(HttpFSConstants.OP_PARAM)).thenReturn(null);
    filter.doFilter(request, response, chain);
    verify(chain).doFilter(request, response);
  }

  @Test
  public void testPutCreateCaseInsensitiveOp() throws Exception {
    when(request.getMethod()).thenReturn("PUT");
    when(request.getParameter(HttpFSConstants.OP_PARAM)).thenReturn("create");
    when(request.getParameter(HttpFSParametersProvider.DataParam.NAME)).thenReturn("true");
    when(request.getContentType()).thenReturn(HttpFSConstants.UPLOAD_CONTENT_TYPE);
    filter.doFilter(request, response, chain);
    verify(chain).doFilter(request, response);
  }
}
