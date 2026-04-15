package com.student.util;

import com.student.exception.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ValidationUtil 单元测试
 */
@DisplayName("ValidationUtil 测试")
class ValidationUtilTest {

    @Nested
    @DisplayName("notNull 测试")
    class NotNullTest {
        @Test
        @DisplayName("非空值应通过验证")
        void shouldPassWhenValueNotNull() {
            assertDoesNotThrow(() -> ValidationUtil.notNull("test", "字段"));
            assertDoesNotThrow(() -> ValidationUtil.notNull(123, "字段"));
        }

        @Test
        @DisplayName("空值应抛出异常")
        void shouldThrowWhenValueNull() {
            ValidationException ex = assertThrows(ValidationException.class,
                () -> ValidationUtil.notNull(null, "用户名"));
            assertEquals("用户名不能为空", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("notEmpty 测试")
    class NotEmptyTest {
        @Test
        @DisplayName("非空字符串应通过验证")
        void shouldPassWhenStringNotEmpty() {
            assertDoesNotThrow(() -> ValidationUtil.notEmpty("hello", "字段"));
        }

        @Test
        @DisplayName("空字符串应抛出异常")
        void shouldThrowWhenStringEmpty() {
            assertThrows(ValidationException.class,
                () -> ValidationUtil.notEmpty("", "用户名"));
            assertThrows(ValidationException.class,
                () -> ValidationUtil.notEmpty("   ", "用户名"));
            assertThrows(ValidationException.class,
                () -> ValidationUtil.notEmpty(null, "用户名"));
        }
    }

    @Nested
    @DisplayName("score 成绩验证测试")
    class ScoreTest {
        @Test
        @DisplayName("有效成绩应通过验证 (0-150)")
        void shouldPassWhenScoreValid() {
            assertDoesNotThrow(() -> ValidationUtil.score(BigDecimal.ZERO, "成绩"));
            assertDoesNotThrow(() -> ValidationUtil.score(new BigDecimal("75.5"), "成绩"));
            assertDoesNotThrow(() -> ValidationUtil.score(new BigDecimal("150"), "成绩"));
            assertDoesNotThrow(() -> ValidationUtil.score(null, "成绩")); // null 允许
        }

        @Test
        @DisplayName("负数成绩应抛出异常")
        void shouldThrowWhenScoreNegative() {
            ValidationException ex = assertThrows(ValidationException.class,
                () -> ValidationUtil.score(new BigDecimal("-1"), "成绩"));
            assertTrue(ex.getMessage().contains("0-150"));
        }

        @Test
        @DisplayName("超过150的成绩应抛出异常")
        void shouldThrowWhenScoreExceeds150() {
            ValidationException ex = assertThrows(ValidationException.class,
                () -> ValidationUtil.score(new BigDecimal("151"), "成绩"));
            assertTrue(ex.getMessage().contains("0-150"));
        }
    }

    @Nested
    @DisplayName("length 长度验证测试")
    class LengthTest {
        @Test
        @DisplayName("符合长度要求应通过验证")
        void shouldPassWhenLengthValid() {
            assertDoesNotThrow(() -> ValidationUtil.length("hello", 1, 10, "字段"));
            assertDoesNotThrow(() -> ValidationUtil.length("ab", 2, 5, "字段"));
        }

        @Test
        @DisplayName("超出长度范围应抛出异常")
        void shouldThrowWhenLengthInvalid() {
            assertThrows(ValidationException.class,
                () -> ValidationUtil.length("a", 2, 10, "用户名"));
            assertThrows(ValidationException.class,
                () -> ValidationUtil.length("verylongstring", 1, 5, "用户名"));
        }
    }
}
