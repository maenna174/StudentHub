package top.isbobo.stu_register.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import top.isbobo.stu_register.common.Result;
import top.isbobo.stu_register.dto.CaptchaResponse;
import top.isbobo.stu_register.service.CaptchaService;

/**
 * 验证码接口控制器。
 * 负责把验证码服务生成的验证码编号和图片返回给前端。
 */
@RestController
public class CaptchaController {

    /** 验证码业务服务，负责生成和校验验证码。 */
    @Autowired
    private CaptchaService captchaService;

    /**
     * 获取新的验证码。
     * 前端提交注册表单时会把 captchaId 和用户输入的 captchaCode 一起提交。
     */
    @GetMapping("/captcha")
    public Result<CaptchaResponse> getCaptcha() {
        return Result.success("获取验证码成功", captchaService.generateCaptcha());
    }
}
