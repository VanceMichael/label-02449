package com.student.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PasswordUtil 单元测试
 */
@DisplayName("PasswordUtil 测试")
class PasswordUtilTest {

    @Nested
    @DisplayName("encrypt 加密测试")
    class EncryptTest {
        @Test
        @DisplayName("加密后密码应包含PBKDF2前缀")
        void shouldContainPbkdf2Prefix() {
            String encrypted = PasswordUtil.encrypt("123456");
            assertTrue(encrypted.startsWith("PBKDF2:"));
        }

        @Test
        @DisplayName("相同密码每次加密结果应不同(因为盐值不同)")
        void shouldGenerateDifferentHashForSamePassword() {
            String encrypted1 = PasswordUtil.encrypt("123456");
            String encrypted2 = PasswordUtil.encrypt("123456");
            assertNotEquals(encrypted1, encrypted2);
        }

        @Test
        @DisplayName("加密结果应包含盐值和哈希值")
        void shouldContainSaltAndHash() {
            String encrypted = PasswordUtil.encrypt("password");
            String[] parts = encrypted.split(":");
            assertEquals(3, parts.length); // PBKDF2:salt:hash
        }
    }

    @Nested
    @DisplayName("verify 验证测试")
    class VerifyTest {
        @Test
        @DisplayName("正确密码应验证通过")
        void shouldVerifyCorrectPassword() {
            String encrypted = PasswordUtil.encrypt("mypassword");
            assertTrue(PasswordUtil.verify("mypassword", encrypted));
        }

        @Test
        @DisplayName("错误密码应验证失败")
        void shouldRejectWrongPassword() {
            String encrypted = PasswordUtil.encrypt("correctpassword");
            assertFalse(PasswordUtil.verify("wrongpassword", encrypted));
        }

        @Test
        @DisplayName("应兼容旧版MD5格式密码")
        void shouldVerifyLegacyMd5Password() {
            // MD5("123456") = e10adc3949ba59abbe56e057f20f883e
            String md5Hash = "e10adc3949ba59abbe56e057f20f883e";
            assertTrue(PasswordUtil.verify("123456", md5Hash));
            assertFalse(PasswordUtil.verify("wrong", md5Hash));
        }
    }

    @Nested
    @DisplayName("isLegacyFormat 格式检测测试")
    class IsLegacyFormatTest {
        @Test
        @DisplayName("MD5格式应识别为旧格式")
        void shouldDetectMd5AsLegacy() {
            assertTrue(PasswordUtil.isLegacyFormat("e10adc3949ba59abbe56e057f20f883e"));
            assertTrue(PasswordUtil.isLegacyFormat("d41d8cd98f00b204e9800998ecf8427e"));
        }

        @Test
        @DisplayName("PBKDF2格式应识别为新格式")
        void shouldDetectPbkdf2AsNew() {
            String encrypted = PasswordUtil.encrypt("test");
            assertFalse(PasswordUtil.isLegacyFormat(encrypted));
        }

        @Test
        @DisplayName("空值应返回false")
        void shouldReturnFalseForNull() {
            assertFalse(PasswordUtil.isLegacyFormat(null));
            assertFalse(PasswordUtil.isLegacyFormat(""));
        }
    }
}
