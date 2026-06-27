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

import org.apache.hadoop.ozone.insight.Component.Type;
import org.junit.jupiter.api.Test;

/**
 * Tests for the Component data class.
 */
public class TestComponent {

  @Test
  public void testTypeOnlyConstructor() {
    Component c = new Component(Type.SCM);
    assertThat(c.getName()).isEqualTo(Type.SCM);
    assertThat(c.getId()).isNull();
    assertThat(c.getHostname()).isNull();
    assertThat(c.getPort()).isEqualTo(0);
  }

  @Test
  public void testTypeAndIdConstructor() {
    Component c = new Component(Type.OM, "om-1");
    assertThat(c.getName()).isEqualTo(Type.OM);
    assertThat(c.getId()).isEqualTo("om-1");
  }

  @Test
  public void testTypeIdHostnameConstructor() {
    Component c = new Component(Type.DATANODE, "dn-1", "host1.example.com");
    assertThat(c.getName()).isEqualTo(Type.DATANODE);
    assertThat(c.getId()).isEqualTo("dn-1");
    assertThat(c.getHostname()).isEqualTo("host1.example.com");
  }

  @Test
  public void testFullConstructor() {
    Component c = new Component(Type.S3G, "s3g-1", "s3host", 9878);
    assertThat(c.getName()).isEqualTo(Type.S3G);
    assertThat(c.getId()).isEqualTo("s3g-1");
    assertThat(c.getHostname()).isEqualTo("s3host");
    assertThat(c.getPort()).isEqualTo(9878);
  }

  @Test
  public void testPrefixWithId() {
    Component c = new Component(Type.SCM, "scm-1");
    assertThat(c.prefix()).isEqualTo("SCM-scm-1");
  }

  @Test
  public void testPrefixWithoutId() {
    Component c = new Component(Type.OM);
    assertThat(c.prefix()).isEqualTo("OM");
  }

  @Test
  public void testPrefixWithEmptyId() {
    Component c = new Component(Type.OM, "");
    assertThat(c.prefix()).isEqualTo("OM");
  }

  @Test
  public void testEqualsSameTypeAndId() {
    Component c1 = new Component(Type.SCM, "id1");
    Component c2 = new Component(Type.SCM, "id1");
    assertThat(c1).isEqualTo(c2);
  }

  @Test
  public void testEqualsDifferentId() {
    Component c1 = new Component(Type.SCM, "id1");
    Component c2 = new Component(Type.SCM, "id2");
    assertThat(c1).isNotEqualTo(c2);
  }

  @Test
  public void testEqualsDifferentType() {
    Component c1 = new Component(Type.SCM, "id1");
    Component c2 = new Component(Type.OM, "id1");
    assertThat(c1).isNotEqualTo(c2);
  }

  @Test
  public void testEqualsNullId() {
    Component c1 = new Component(Type.SCM);
    Component c2 = new Component(Type.SCM);
    assertThat(c1).isEqualTo(c2);
  }

  @Test
  public void testEqualsNull() {
    Component c = new Component(Type.SCM);
    assertThat(c).isNotEqualTo(null);
  }

  @Test
  public void testEqualsDifferentClass() {
    Component c = new Component(Type.SCM);
    assertThat(c).isNotEqualTo("not a component");
  }

  @Test
  public void testHashCodeConsistent() {
    Component c1 = new Component(Type.SCM, "id1");
    Component c2 = new Component(Type.SCM, "id1");
    assertThat(c1.hashCode()).isEqualTo(c2.hashCode());
  }

  @Test
  public void testHashCodeDiffers() {
    Component c1 = new Component(Type.SCM, "id1");
    Component c2 = new Component(Type.OM, "id2");
    assertThat(c1.hashCode()).isNotEqualTo(c2.hashCode());
  }

  @Test
  public void testAllTypes() {
    for (Type type : Type.values()) {
      Component c = new Component(type);
      assertThat(c.getName()).isEqualTo(type);
    }
    assertThat(Type.values()).containsExactly(
        Type.SCM, Type.OM, Type.DATANODE, Type.S3G, Type.RECON);
  }
}
