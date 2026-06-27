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

package org.apache.hadoop.hdds.utils.db;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.rocksdb.RocksDBException;

/**
 * Tests for RocksDatabaseException.
 */
public class TestRocksDatabaseException {

  @Test
  public void testConstructorWithMessage() {
    RocksDatabaseException ex = new RocksDatabaseException("test error");
    assertThat(ex.getMessage()).isEqualTo("test error");
    assertThat(ex.getCause()).isNull();
    assertThat(ex).isInstanceOf(IOException.class);
  }

  @Test
  public void testDefaultConstructor() {
    RocksDatabaseException ex = new RocksDatabaseException();
    assertThat(ex.getMessage()).isNull();
    assertThat(ex.getCause()).isNull();
  }

  @Test
  public void testConstructorWithGenericCause() {
    Exception cause = new RuntimeException("generic error");
    RocksDatabaseException ex = new RocksDatabaseException(
        "wrapped error", cause);
    assertThat(ex.getMessage()).isEqualTo("wrapped error");
    assertThat(ex.getCause()).isEqualTo(cause);
  }

  @Test
  public void testConstructorWithRocksDBException() {
    RocksDBException cause = new RocksDBException("rocksdb failure");
    RocksDatabaseException ex = new RocksDatabaseException(
        "operation failed", cause);
    assertThat(ex.getMessage()).contains("operation failed");
    assertThat(ex.getCause()).isEqualTo(cause);
  }
}
