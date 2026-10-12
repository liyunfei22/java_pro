package com.javapro.framework.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证码生成器单元测试
 */
class CaptchaUtilTest {

    private static final String ALLOWED_CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";

    @Test
    @DisplayName("验证码为 4 位无混淆字符的大写字母数字")
    void codeFormat() {
        Set<String> allowed = Set.of(ALLOWED_CHARS.split(""));
        for (int i = 0; i < 100; i++) {
            String code = CaptchaUtil.generate(120, 40).code();
            assertEquals(4, code.length());
            for (char c : code.toCharArray()) {
                assertTrue(allowed.contains(String.valueOf(c)), "出现混淆字符: " + c);
            }
        }
    }

    @Test
    @DisplayName("生成的图片是合法 PNG")
    void imageIsPng() {
        CaptchaUtil.CaptchaImage image = CaptchaUtil.generate(120, 40);
        byte[] bytes = Base64.getDecoder().decode(image.base64Image());
        assertTrue(bytes.length > 100);
        // PNG 魔数: 89 50 4E 47
        assertEquals((byte) 0x89, bytes[0]);
        assertEquals((byte) 0x50, bytes[1]);
        assertEquals((byte) 0x4E, bytes[2]);
        assertEquals((byte) 0x47, bytes[3]);
    }

    @Test
    @DisplayName("验证码具有随机性")
    void randomness() {
        // 4 位 31 字符集,两次相同概率约百万分之一,取三次断言不全相等
        String a = CaptchaUtil.generate(120, 40).code();
        String b = CaptchaUtil.generate(120, 40).code();
        String c = CaptchaUtil.generate(120, 40).code();
        assertFalse(a.equals(b) && b.equals(c), "验证码疑似固定输出");
    }
}
