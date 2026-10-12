package com.javapro.framework.util;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Random;

/**
 * 图形验证码生成器(纯 AWT 实现,无第三方依赖)。
 * <p>字符集排除了易混淆的 0/O/1/I/l,服务端比对时忽略大小写。</p>
 */
public final class CaptchaUtil {

    private static final String CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 4;
    private static final Random RANDOM = new SecureRandom();

    private CaptchaUtil() {
    }

    /**
     * @return code 验证码文本;base64Image PNG 图片的 Base64 字符串(不含 data: 前缀)
     */
    public static CaptchaImage generate(int width, int height) {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, width, height);

            // 干扰线
            for (int i = 0; i < 6; i++) {
                g.setColor(randomColor(180, 255));
                g.setStroke(new BasicStroke(1.4f));
                g.drawLine(RANDOM.nextInt(width), RANDOM.nextInt(height),
                        RANDOM.nextInt(width), RANDOM.nextInt(height));
            }

            // 逐字符绘制(随机颜色 + 轻微旋转)
            Font font = new Font(Font.SANS_SERIF, Font.BOLD, (int) (height * 0.62));
            g.setFont(font);
            int x = width / (CODE_LENGTH + 1);
            for (int i = 0; i < CODE_LENGTH; i++) {
                g.setColor(randomColor(20, 130));
                double theta = (RANDOM.nextInt(40) - 20) * Math.PI / 180;
                int charX = x * (i + 1) - font.getSize() / 3;
                int charY = height / 2 + font.getSize() / 3;
                g.rotate(theta, charX, charY);
                g.drawChars(new char[]{code.charAt(i)}, 0, 1, charX, charY);
                g.rotate(-theta, charX, charY);
            }
        } finally {
            g.dispose();
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return new CaptchaImage(code.toString(), Base64.getEncoder().encodeToString(out.toByteArray()));
        } catch (IOException e) {
            throw new IllegalStateException("验证码图片生成失败", e);
        }
    }

    private static Color randomColor(int low, int high) {
        int span = high - low;
        return new Color(low + RANDOM.nextInt(span), low + RANDOM.nextInt(span), low + RANDOM.nextInt(span));
    }

    public record CaptchaImage(String code, String base64Image) {
    }
}
