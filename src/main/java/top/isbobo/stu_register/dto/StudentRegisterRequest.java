package top.isbobo.stu_register.dto;

import lombok.Data;

/**
 * 学生注册请求参数。
 * 字段名称需要和前端 JSON 里的属性名保持一致。
 */
@Data
public class StudentRegisterRequest {

    /** 学号，要求 8 位数字。 */
    private String studentId;

    /** 登录账号，要求 4-16 位字母、数字或下划线。 */
    private String username;

    /** 登录密码，保存前会进行 BCrypt 加密。 */
    private String password;

    /** 重复密码，用于确认两次输入一致。 */
    private String confirmPassword;

    /** 真实姓名，要求 2-4 个汉字。 */
    private String realName;

    /** 邮箱地址，要求唯一。 */
    private String email;

    /** 手机号，要求唯一。 */
    private String phone;

    /** 出生日期，格式为 yyyy-MM-dd。 */
    private String birthday;

    /** 验证码编号，由获取验证码接口返回。 */
    private String captchaId;

    /** 用户输入的验证码。 */
    private String captchaCode;
}
