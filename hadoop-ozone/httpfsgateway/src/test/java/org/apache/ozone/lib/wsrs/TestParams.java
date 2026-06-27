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

package org.apache.ozone.lib.wsrs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Tests for the Param hierarchy and Parameters container.
 */
public class TestParams {

  // Concrete subclasses for testing abstract param types.

  private static class TestBooleanParam extends BooleanParam {
    TestBooleanParam() {
      super("testBool", false);
    }
  }

  private static class TestIntegerParam extends IntegerParam {
    TestIntegerParam() {
      super("testInt", 0);
    }
  }

  private static class TestLongParam extends LongParam {
    TestLongParam() {
      super("testLong", 0L);
    }
  }

  private static class TestShortParam extends ShortParam {
    TestShortParam() {
      super("testShort", (short) 0);
    }
  }

  private static class TestShortOctalParam extends ShortParam {
    TestShortOctalParam() {
      super("testShortOctal", (short) 0, 8);
    }
  }

  private enum Color { RED, GREEN, BLUE }

  private static class TestEnumParam extends EnumParam<Color> {
    TestEnumParam() {
      super("testEnum", Color.class, Color.RED);
    }
  }

  private static class TestEnumSetParam extends EnumSetParam<Color> {
    TestEnumSetParam() {
      super("testEnumSet", Color.class, EnumSet.noneOf(Color.class));
    }
  }

  private static class TestStringParam extends StringParam {
    TestStringParam() {
      super("testStr", null);
    }
  }

  private static class TestPatternStringParam extends StringParam {
    TestPatternStringParam() {
      super("testPatternStr", null, Pattern.compile("[a-z]+"));
    }
  }

  // --- BooleanParam ---

  @Test
  public void testBooleanParseTrue() {
    TestBooleanParam p = new TestBooleanParam();
    p.parseParam("true");
    assertThat(p.value()).isTrue();
  }

  @Test
  public void testBooleanParseTrueCaseInsensitive() {
    TestBooleanParam p = new TestBooleanParam();
    p.parseParam("TRUE");
    assertThat(p.value()).isTrue();
  }

  @Test
  public void testBooleanParseFalse() {
    TestBooleanParam p = new TestBooleanParam();
    p.parseParam("false");
    assertThat(p.value()).isFalse();
  }

  @Test
  public void testBooleanParseInvalid() {
    TestBooleanParam p = new TestBooleanParam();
    assertThatThrownBy(() -> p.parseParam("notaboolean"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  public void testBooleanDefault() {
    TestBooleanParam p = new TestBooleanParam();
    assertThat(p.value()).isFalse();
    assertThat(p.getName()).isEqualTo("testBool");
  }

  @Test
  public void testBooleanDomain() {
    TestBooleanParam p = new TestBooleanParam();
    assertThat(p.getDomain()).isEqualTo("a boolean");
  }

  @Test
  public void testBooleanParseBlankKeepsDefault() {
    TestBooleanParam p = new TestBooleanParam();
    p.parseParam("  ");
    assertThat(p.value()).isFalse();
  }

  // --- IntegerParam ---

  @Test
  public void testIntegerParse() {
    TestIntegerParam p = new TestIntegerParam();
    p.parseParam("42");
    assertThat(p.value()).isEqualTo(42);
  }

  @Test
  public void testIntegerParseNegative() {
    TestIntegerParam p = new TestIntegerParam();
    p.parseParam("-10");
    assertThat(p.value()).isEqualTo(-10);
  }

  @Test
  public void testIntegerParseInvalid() {
    TestIntegerParam p = new TestIntegerParam();
    assertThatThrownBy(() -> p.parseParam("abc"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  public void testIntegerDomain() {
    TestIntegerParam p = new TestIntegerParam();
    assertThat(p.getDomain()).isEqualTo("an integer");
  }

  // --- LongParam ---

  @Test
  public void testLongParse() {
    TestLongParam p = new TestLongParam();
    p.parseParam("9876543210");
    assertThat(p.value()).isEqualTo(9876543210L);
  }

  @Test
  public void testLongParseInvalid() {
    TestLongParam p = new TestLongParam();
    assertThatThrownBy(() -> p.parseParam("not_a_long"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  public void testLongDomain() {
    TestLongParam p = new TestLongParam();
    assertThat(p.getDomain()).isEqualTo("a long");
  }

  // --- ShortParam ---

  @Test
  public void testShortParse() {
    TestShortParam p = new TestShortParam();
    p.parseParam("100");
    assertThat(p.value()).isEqualTo((short) 100);
  }

  @Test
  public void testShortParseOctal() {
    TestShortOctalParam p = new TestShortOctalParam();
    p.parseParam("755");
    assertThat(p.value()).isEqualTo(Short.parseShort("755", 8));
  }

  @Test
  public void testShortParseInvalid() {
    TestShortParam p = new TestShortParam();
    assertThatThrownBy(() -> p.parseParam("xyz"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  public void testShortDomain() {
    TestShortParam p = new TestShortParam();
    assertThat(p.getDomain()).isEqualTo("a short");
  }

  // --- EnumParam ---

  @Test
  public void testEnumParse() {
    TestEnumParam p = new TestEnumParam();
    p.parseParam("GREEN");
    assertThat(p.value()).isEqualTo(Color.GREEN);
  }

  @Test
  public void testEnumParseLowercase() {
    TestEnumParam p = new TestEnumParam();
    p.parseParam("blue");
    assertThat(p.value()).isEqualTo(Color.BLUE);
  }

  @Test
  public void testEnumParseInvalid() {
    TestEnumParam p = new TestEnumParam();
    assertThatThrownBy(() -> p.parseParam("YELLOW"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  public void testEnumDefault() {
    TestEnumParam p = new TestEnumParam();
    assertThat(p.value()).isEqualTo(Color.RED);
  }

  @Test
  public void testEnumDomain() {
    TestEnumParam p = new TestEnumParam();
    assertThat(p.getDomain()).contains("RED");
    assertThat(p.getDomain()).contains("GREEN");
    assertThat(p.getDomain()).contains("BLUE");
  }

  // --- EnumSetParam ---

  @Test
  public void testEnumSetParseSingle() {
    TestEnumSetParam p = new TestEnumSetParam();
    p.parseParam("RED");
    assertThat(p.value()).containsExactly(Color.RED);
  }

  @Test
  public void testEnumSetParseMultiple() {
    TestEnumSetParam p = new TestEnumSetParam();
    p.parseParam("RED,BLUE");
    assertThat(p.value()).containsExactlyInAnyOrder(Color.RED, Color.BLUE);
  }

  @Test
  public void testEnumSetParseWithSpaces() {
    TestEnumSetParam p = new TestEnumSetParam();
    p.parseParam("red , green");
    assertThat(p.value()).containsExactlyInAnyOrder(Color.RED, Color.GREEN);
  }

  @Test
  public void testEnumSetParseInvalid() {
    TestEnumSetParam p = new TestEnumSetParam();
    assertThatThrownBy(() -> p.parseParam("YELLOW"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  public void testEnumSetToString() {
    EnumSet<Color> set = EnumSet.of(Color.RED, Color.BLUE);
    assertThat(EnumSetParam.toString(set)).contains("RED");
    assertThat(EnumSetParam.toString(set)).contains("BLUE");
  }

  @Test
  public void testEnumSetToStringEmpty() {
    assertThat(EnumSetParam.toString(EnumSet.noneOf(Color.class))).isEmpty();
    assertThat(EnumSetParam.toString(null)).isEmpty();
  }

  @Test
  public void testEnumSetDomain() {
    TestEnumSetParam p = new TestEnumSetParam();
    assertThat(p.getDomain()).contains("RED");
    assertThat(p.getDomain()).contains("GREEN");
    assertThat(p.getDomain()).contains("BLUE");
  }

  // --- StringParam ---

  @Test
  public void testStringParse() {
    TestStringParam p = new TestStringParam();
    p.parseParam("hello");
    assertThat(p.value()).isEqualTo("hello");
  }

  @Test
  public void testStringParseNull() {
    TestStringParam p = new TestStringParam();
    p.parseParam(null);
    assertThat(p.value()).isNull();
  }

  @Test
  public void testStringParseEmpty() {
    TestStringParam p = new TestStringParam();
    p.parseParam("");
    assertThat(p.value()).isNull();
  }

  @Test
  public void testStringParseTrimmed() {
    TestStringParam p = new TestStringParam();
    p.parseParam("  hello  ");
    assertThat(p.value()).isEqualTo("hello");
  }

  @Test
  public void testStringWithPatternValid() {
    TestPatternStringParam p = new TestPatternStringParam();
    p.parseParam("abc");
    assertThat(p.value()).isEqualTo("abc");
  }

  @Test
  public void testStringWithPatternInvalid() {
    TestPatternStringParam p = new TestPatternStringParam();
    assertThatThrownBy(() -> p.parseParam("ABC123"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  public void testStringDomain() {
    TestStringParam p = new TestStringParam();
    assertThat(p.getDomain()).isEqualTo("a string");
  }

  @Test
  public void testStringPatternDomain() {
    TestPatternStringParam p = new TestPatternStringParam();
    assertThat(p.getDomain()).isEqualTo("[a-z]+");
  }

  // --- Param.toString ---

  @Test
  public void testParamToStringWithValue() {
    TestIntegerParam p = new TestIntegerParam();
    p.parseParam("42");
    assertThat(p.toString()).isEqualTo("42");
  }

  @Test
  public void testParamToStringNull() {
    TestStringParam p = new TestStringParam();
    assertThat(p.toString()).isEqualTo("NULL");
  }

  // --- Parameters ---

  @Test
  public void testParametersGet() {
    TestIntegerParam intParam = new TestIntegerParam();
    intParam.parseParam("42");

    Map<String, List<Param<?>>> paramMap = new HashMap<>();
    List<Param<?>> paramList = new ArrayList<>();
    paramList.add(intParam);
    paramMap.put("testInt", paramList);

    Parameters params = new Parameters(paramMap);
    Integer value = params.get("testInt", TestIntegerParam.class);
    assertThat(value).isEqualTo(42);
  }

  @Test
  public void testParametersGetMissing() {
    Parameters params = new Parameters(new HashMap<>());
    Integer value = params.get("missing", TestIntegerParam.class);
    assertThat(value).isNull();
  }

  @Test
  public void testParametersGetValues() {
    TestStringParam p1 = new TestStringParam();
    p1.parseParam("a");
    TestStringParam p2 = new TestStringParam();
    p2.parseParam("b");

    Map<String, List<Param<?>>> paramMap = new HashMap<>();
    List<Param<?>> paramList = new ArrayList<>();
    paramList.add(p1);
    paramList.add(p2);
    paramMap.put("testStr", paramList);

    Parameters params = new Parameters(paramMap);
    List<String> values = params.getValues("testStr", TestStringParam.class);
    assertThat(values).containsExactly("a", "b");
  }

  @Test
  public void testParametersGetValuesEmpty() {
    Parameters params = new Parameters(new HashMap<>());
    List<String> values = params.getValues("missing", TestStringParam.class);
    assertThat(values).isEmpty();
  }
}
