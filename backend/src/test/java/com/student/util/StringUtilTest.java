package com.student.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * StringUtil 单元测试
 */
@DisplayName("StringUtil 测试")
class StringUtilTest {

    @Test
    @DisplayName("isEmpty 应正确判断空字符串")
    void testIsEmpty() {
        assertTrue(StringUtil.isEmpty(null));
        assertTrue(StringUtil.isEmpty(""));
        assertTrue(StringUtil.isEmpty("   "));
        assertFalse(StringUtil.isEmpty("hello"));
        assertFalse(StringUtil.isEmpty(" a "));
    }

    @Test
    @DisplayName("isNotEmpty 应正确判断非空字符串")
    void testIsNotEmpty() {
        assertFalse(StringUtil.isNotEmpty(null));
        assertFalse(StringUtil.isNotEmpty(""));
        assertFalse(StringUtil.isNotEmpty("   "));
        assertTrue(StringUtil.isNotEmpty("hello"));
        assertTrue(StringUtil.isNotEmpty(" a "));
    }
}
