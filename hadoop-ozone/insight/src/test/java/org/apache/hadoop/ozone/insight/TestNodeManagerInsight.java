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
import java.util.List;
import java.util.Map;
import org.apache.hadoop.ozone.insight.Component.Type;
import org.apache.hadoop.ozone.insight.scm.NodeManagerInsight;
import org.junit.jupiter.api.Test;

/**
 * Tests for NodeManagerInsight.
 */
public class TestNodeManagerInsight {

  @Test
  public void testGetDescription() {
    NodeManagerInsight insight = new NodeManagerInsight();
    assertThat(insight.getDescription())
        .isEqualTo("SCM Datanode management related information.");
  }

  @Test
  public void testGetRelatedLoggers() {
    NodeManagerInsight insight = new NodeManagerInsight();
    List<LoggerSource> loggers = insight.getRelatedLoggers(false,
        new HashMap<>());
    assertThat(loggers).hasSize(1);
    assertThat(loggers.get(0).getComponent().getName()).isEqualTo(Type.SCM);
    assertThat(loggers.get(0).getLevel())
        .isEqualTo(LoggerSource.Level.DEBUG);
  }

  @Test
  public void testGetRelatedLoggersVerbose() {
    NodeManagerInsight insight = new NodeManagerInsight();
    List<LoggerSource> loggers = insight.getRelatedLoggers(true,
        new HashMap<>());
    assertThat(loggers).hasSize(1);
    assertThat(loggers.get(0).getLevel())
        .isEqualTo(LoggerSource.Level.TRACE);
  }

  @Test
  public void testGetMetrics() {
    NodeManagerInsight insight = new NodeManagerInsight();
    List<MetricGroupDisplay> metrics = insight.getMetrics(new HashMap<>());
    assertThat(metrics).hasSize(2);

    MetricGroupDisplay nodeCounters = metrics.get(0);
    assertThat(nodeCounters.getDescription()).isEqualTo("Node counters");
    assertThat(nodeCounters.getComponent().getName()).isEqualTo(Type.SCM);
    assertThat(nodeCounters.getMetrics()).isNotEmpty();

    MetricGroupDisplay hbStats = metrics.get(1);
    assertThat(hbStats.getDescription()).isEqualTo("HB processing stats");
    assertThat(hbStats.getMetrics()).hasSize(2);
  }

  @Test
  public void testDefaultLevelNonVerbose() {
    NodeManagerInsight insight = new NodeManagerInsight();
    assertThat(insight.defaultLevel(false))
        .isEqualTo(LoggerSource.Level.DEBUG);
  }

  @Test
  public void testDefaultLevelVerbose() {
    NodeManagerInsight insight = new NodeManagerInsight();
    assertThat(insight.defaultLevel(true))
        .isEqualTo(LoggerSource.Level.TRACE);
  }

  @Test
  public void testFilterLogWithNullFilters() {
    NodeManagerInsight insight = new NodeManagerInsight();
    assertThat(insight.filterLog(null, "some log line")).isTrue();
  }

  @Test
  public void testFilterLogWithEmptyFilters() {
    NodeManagerInsight insight = new NodeManagerInsight();
    Map<String, String> filters = new HashMap<>();
    assertThat(insight.filterLog(filters, "some log line")).isTrue();
  }

  @Test
  public void testFilterLogWithMatchingFilter() {
    NodeManagerInsight insight = new NodeManagerInsight();
    Map<String, String> filters = new HashMap<>();
    filters.put("datanode", "dn-1");
    assertThat(insight.filterLog(filters,
        "Log message [datanode=dn-1] heartbeat")).isTrue();
  }

  @Test
  public void testFilterLogWithNonMatchingFilter() {
    NodeManagerInsight insight = new NodeManagerInsight();
    Map<String, String> filters = new HashMap<>();
    filters.put("datanode", "dn-1");
    assertThat(insight.filterLog(filters,
        "Log message [datanode=dn-2] heartbeat")).isFalse();
  }

  @Test
  public void testGetConfigurationClassesDefault() {
    NodeManagerInsight insight = new NodeManagerInsight();
    assertThat(insight.getConfigurationClasses()).isEmpty();
  }
}
