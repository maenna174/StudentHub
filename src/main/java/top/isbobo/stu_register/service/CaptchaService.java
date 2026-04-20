package top.isbobo.stu_register.service;

import org.springframework.stereotype.Service;
import top.isbobo.stu_register.dto.CaptchaResponse;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 验证码业务服务。
 * 负责生成验证码图片、临时保存验证码，以及校验用户输入。
 */
@Service
public class CaptchaService {

    /**
     * 内部验证码信息对象。
     * code 保存验证码内容，expireTime 保存过期时间。
     */
    private static class CaptchaInfo {

        /** 验证码文本内容。 */
        private String code;

        /** 验证码过期时间。 */
        private LocalDateTime expireTime;

        /** 创建验证码信息对象。 */
        public CaptchaInfo(String code, LocalDateTime expireTime) {
            this.code = code;
            this.expireTime = expireTime;
        }

        /** 获取验证码文本。 */
        public String getCode() {
            return code;
        }

        /** 获取验证码过期时间。 */
        public LocalDateTime getExpireTime() {
            return expireTime;
        }
    }

    /**
     * 内存验证码存储。
     * 使用 ConcurrentHashMap 是为了在多个请求同时访问时保证线程安全。
     */
    private final ConcurrentHashMap<String, CaptchaInfo> captchaStore = new ConcurrentHashMap<>();

    /**
     * 生成新的验证码。
     * 返回验证码 ID 和 Base64 图片，前端提交时再携带验证码 ID 进行校验。
     */
    public CaptchaResponse generateCaptcha() {
        // 生成 4 位数字验证码。
        String code = generateCode();

        // 为验证码生成唯一 ID，避免直接把正确答案暴露给前端。
        String captchaId = UUID.randomUUID().toString();

        // 验证码有效期设置为 5 分钟。
        LocalDateTime expireTime = LocalDateTime.now().plusMinutes(5);

        // 保存验证码，等待用户提交表单时校验。
        captchaStore.put(captchaId, new CaptchaInfo(code, expireTime));

        // 把验证码文本绘制成图片，并转换为 Base64。
        String imageBase64 = generateCaptchaImageBase64(code);

        return new CaptchaResponse(captchaId, imageBase64);
    }

    /**
     * 校验验证码。
     * 验证成功或失败后都会删除验证码，避免同一个验证码被重复使用。
     */
    public boolean validateCaptcha(String captchaId, String inputCode) {
        // 参数缺失时直接校验失败。
        if (captchaId == null || inputCode == null) {
            return false;
        }

        // 根据验证码 ID 查找之前保存的验证码信息。
        CaptchaInfo captchaInfo = captchaStore.get(captchaId);
        if (captchaInfo == null) {
            return false;
        }

        // 过期验证码会被移除，并返回校验失败。
        if (LocalDateTime.now().isAfter(captchaInfo.getExpireTime())) {
            captchaStore.remove(captchaId);
            return false;
        }

        // 忽略大小写比较验证码内容，同时去掉用户输入两端空格。
        boolean result = captchaInfo.getCode().equalsIgnoreCase(inputCode.trim());

        // 验证后立即删除，防止重复使用
        captchaStore.remove(captchaId);

        return result;
    }

    /**
     * 生成 4 位数字验证码文本。
     */
    private String generateCode() {
        Random random = new Random();
        int number = 1000 + random.nextInt(9000);
        return String.valueOf(number);
    }

    /**
     * 将验证码文本绘制为 PNG 图片，并转换为 Base64 字符串。
     */
    private String generateCaptchaImageBase64(String code) {
        try {
            // 验证码图片尺寸。
            int width = 120;
            int height = 40;

            // 创建图片画布。
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();

            // 背景
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, width, height);

            // 干扰线
            Random random = new Random();
            for (int i = 0; i < 8; i++) {
                g.setColor(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
                int x1 = random.nextInt(width);
                int y1 = random.nextInt(height);
                int x2 = random.nextInt(width);
                int y2 = random.nextInt(height);
                g.drawLine(x1, y1, x2, y2);
            }

            // 验证码文字
            g.setFont(new Font("Arial", Font.BOLD, 28));
            g.setColor(Color.BLACK);
            g.drawString(code, 20, 30);

            // 释放绘图资源。
            g.dispose();

            // 将图片写入内存输出流。
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "png", outputStream);

            // 拼接 data URL，前端 img 标签可以直接显示。
            return "data:image/png;base64," +
                    Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception e) {
            // 图片生成异常时转为运行时异常，交给调用方处理。
            throw new RuntimeException("生成验证码失败");
        }
    }
}
