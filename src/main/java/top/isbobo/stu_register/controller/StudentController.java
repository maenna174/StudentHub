package top.isbobo.stu_register.controller;

import top.isbobo.stu_register.common.Result;
import top.isbobo.stu_register.dto.StudentRegisterRequest;
import top.isbobo.stu_register.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 学生注册接口控制器。
 * 接收前端注册表单数据，并交给业务层处理。
 */
@RestController
@RequestMapping("/students")
public class StudentController {

    /** 学生注册业务服务。 */
    @Autowired
    private StudentService studentService;

    /**
     * 学生注册接口。
     * @param request 前端传入的注册信息
     * @return 注册成功或失败的统一响应
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody StudentRegisterRequest request) {
        return studentService.register(request);
    }
}
