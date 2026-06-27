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

package org.apache.hadoop.ozone.insight;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;
import org.apache.hadoop.ozone.insight.Component.Type;
import org.junit.jupiter.api.Test;

/**
 * Tests for MetricDisplay and MetricGroupDisplay.
 */
public class TestMetricDisplayClasses {

  // --- MetricDisplay ---

  @Test
  public void testMetricDisplayTwoArgConstructor() {
    MetricDisplay md = new MetricDisplay("Bytes received", "rpc_received_bytes");
    assertThat(md.getDescription()).isEqualTo("Bytes received");
    assertThat(md.getId()).isEqualTo("rpc_received_bytes");
    assertThat(md.getFilter()).isEmpty();
  }

  @Test
  public void testMetricDisplayWithFilter() {
    Map<String, String> filter = new HashMap<>();
    filter.put("type", "CreateKey");
    MetricDisplay md = new MetricDisplay("Create calls",
        "om_counter", filter);
    assertThat(md.getDescription()).isEqualTo("Create calls");
    assertThat(md.getId()).isEqualTo("om_counter");
    assertThat(md.getFilter()).containsEntry("type", "CreateKey");
  }

  @Test
  public void testMetricDisplayCheckLineReturnsFalse() {
    MetricDisplay md = new MetricDisplay("test", "test_metric");
    assertThat(md.checkLine("any line")).isFalse();
  }

  // --- MetricGroupDisplay ---

  @Test
  public void testMetricGroupDisplayWithComponent() {
    Component component = new Component(Type.SCM, "scm-1");
    MetricGroupDisplay mgd = new MetricGroupDisplay(component, "Node counters");
    assertThat(mgd.getDescription()).isEqualTo("Node counters");
    assertThat(mgd.getComponent()).isEqualTo(component);
    assertThat(mgd.getMetrics()).isEmpty();
  }

  @Test
  public void testMetricGroupDisplayWithType() {
    MetricGroupDisplay mgd = new MetricGroupDisplay(Type.OM, "RPC metrics");
    assertThat(mgd.getDescription()).isEqualTo("RPC metrics");
    assertThat(mgd.getComponent().getName()).isEqualTo(Type.OM);
  }

  @Test
  public void testMetricGroupDisplayAddMetrics() {
    MetricGroupDisplay mgd = new MetricGroupDisplay(Type.SCM, "Connections");
    MetricDisplay md1 = new MetricDisplay("Open", "rpc_open");
    MetricDisplay md2 = new MetricDisplay("Closed", "rpc_closed");
    mgd.addMetrics(md1);
    mgd.addMetrics(md2);
    assertThat(mgd.getMetrics()).containsExactly(md1, md2);
  }

  // --- LoggerSource ---

  @Test
  public void testLoggerSourceWithComponent() {
    Component comp = new Component(Type.SCM, "scm-1");
    LoggerSource ls = new LoggerSource(comp, "org.example.Logger",
        LoggerSource.Level.DEBUG);
    assertThat(ls.getComponent()).isEqualTo(comp);
    assertThat(ls.getLoggerName()).isEqualTo("org.example.Logger");
    assertThat(ls.getLevel()).isEqualTo(LoggerSource.Level.DEBUG);
  }

  @Test
  public void testLoggerSourceWithTypeAndClass() {
    LoggerSource ls = new LoggerSource(Type.OM, String.class,
        LoggerSource.Level.TRACE);
    assertThat(ls.getComponent().getName()).isEqualTo(Type.OM);
    assertThat(ls.getLoggerName()).isEqualTo("java.lang.String");
    assertThat(ls.getLevel()).isEqualTo(LoggerSource.Level.TRACE);
  }

  @Test
  public void testLoggerSourceLevelValues() {
    assertThat(LoggerSource.Level.values()).containsExactly(
        LoggerSource.Level.TRACE,
        LoggerSource.Level.DEBUG,
        LoggerSource.Level.INFO,
        LoggerSource.Level.WARN,
        LoggerSource.Level.ERROR);
  }
}
