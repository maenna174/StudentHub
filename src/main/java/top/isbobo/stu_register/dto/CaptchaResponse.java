package top.isbobo.stu_register.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 验证码接口返回给前端的数据。
 */
@Data
@AllArgsConstructor
public class CaptchaResponse {

    /** 验证码唯一编号，注册提交时用于找到对应验证码。 */
    private String captchaId;

    /** Base64 格式的验证码图片，可直接赋值给 img 标签的 src。 */
    private String imageBase64;
}
