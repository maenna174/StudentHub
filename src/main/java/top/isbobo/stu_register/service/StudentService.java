package top.isbobo.stu_register.service;

import top.isbobo.stu_register.common.Result;
import top.isbobo.stu_register.dto.StudentRegisterRequest;
import top.isbobo.stu_register.entity.Student;
import top.isbobo.stu_register.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;

/**
 * 学生注册业务服务。
 * 负责参数校验、验证码校验、唯一性检查、密码加密和保存学生信息。
 */
@Service
public class StudentService {


    /** 验证码服务，用于校验用户提交的验证码。 */
    @Autowired
    private CaptchaService captchaService;

    /** 学生数据库访问对象。 */
    @Autowired
    private StudentRepository studentRepository;

    /** BCrypt 密码加密器，用于避免保存明文密码。 */
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
g
    /**
     * 注册学生账号。
     * @param request 前端提交的注册表单
     * @return 注册结果
     */
    public Result<String> register(StudentRegisterRequest request) {
        // 1. 非空简单校验
        if (request.getStudentId() == null || request.getStudentId().trim().isEmpty()) {
            return Result.error("学号不能为空");
        }
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            return Result.error("密码不能为空");
        }
        if (request.getConfirmPassword() == null || request.getConfirmPassword().trim().isEmpty()) {
            return Result.error("确认密码不能为空");
        }
        if (request.getRealName() == null || request.getRealName().trim().isEmpty()) {
            return Result.error("真实姓名不能为空");
        }
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            return Result.error("邮箱不能为空");
        }
        if (request.getPhone() == null || request.getPhone().trim().isEmpty()) {
            return Result.error("手机号不能为空");
        }
        if (request.getBirthday() == null || request.getBirthday().trim().isEmpty()) {
            return Result.error("出生日期不能为空");
        }

        if (request.getCaptchaId() == null || request.getCaptchaId().trim().isEmpty()) {
            return Result.error("验证码ID不能为空");
        }
        if (request.getCaptchaCode() == null || request.getCaptchaCode().trim().isEmpty()) {
            return Result.error("验证码不能为空");
        }


        // 2. 去除首尾空格，避免用户误输入空格导致数据不一致。
        String studentId = request.getStudentId().trim();
        String username = request.getUsername().trim();
        String password = request.getPassword().trim();
        String confirmPassword = request.getConfirmPassword().trim();
        String realName = request.getRealName().trim();
        String email = request.getEmail().trim();
        String phone = request.getPhone().trim();
        String birthdayStr = request.getBirthday().trim();
        String captchaId = request.getCaptchaId().trim();
        String captchaCode = request.getCaptchaCode().trim();

        // 3. 格式校验：学号必须是 8 位数字。
        if (!studentId.matches("^\\d{8}$")) {
            return Result.error("学号必须是8位数字");
        }

        // 用户名只允许字母、数字和下划线，长度为 4-16 位。
        if (!username.matches("^[a-zA-Z0-9_]{4,16}$")) {
            return Result.error("用户名必须是4-16位字母、数字或下划线");
        }

        // 密码要求 6-20 位，并且必须同时包含字母和数字。
        if (!password.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,20}$")) {
            return Result.error("密码必须是6-20位且包含字母和数字");
        }

        // 两次输入的密码必须完全一致。
        if (!password.equals(confirmPassword)) {
            return Result.error("两次输入的密码不一致");
        }

        // 真实姓名限制为 2-4 个汉字。
        if (!realName.matches("^[\\u4e00-\\u9fa5]{2,4}$")) {
            return Result.error("真实姓名必须是2-4个汉字");
        }

        // 邮箱格式校验。
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return Result.error("邮箱格式不正确");
        }

        // 手机号要求中国大陆常见 11 位手机号格式。
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            return Result.error("手机号格式不正确");
        }

        // 4. 生日校验
        LocalDate birthday;
        try {
            // 将字符串生日转换为 LocalDate。
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            birthday = LocalDate.parse(birthdayStr, formatter);
        } catch (Exception e) {
            return Result.error("出生日期格式必须为 yyyy-MM-dd");
        }

        // 根据出生日期计算年龄，并限制年龄范围。
        int age = Period.between(birthday, LocalDate.now()).getYears();
        if (age < 18 || age > 25) {
            return Result.error("年龄必须在18到25岁之间");
        }

        // 先校验验证码，验证码错误或过期则不继续注册。
        if (!captchaService.validateCaptcha(captchaId, captchaCode)) {
            return Result.error("验证码错误或已过期");
        }

        // 5. 唯一性校验
        if (studentRepository.existsByStudentId(studentId)) {
            return Result.error("学号已存在");
        }

        if (studentRepository.existsByUsername(username)) {
            return Result.error("用户名已存在");
        }

        if (studentRepository.existsByEmail(email)) {
            return Result.error("邮箱已存在");
        }

        if (studentRepository.existsByPhone(phone)) {
            return Result.error("手机号已存在");
        }

        // 6. 密码哈希：使用 BCrypt 加密后再保存到数据库。
        String encodedPassword = passwordEncoder.encode(password);

        // 7. 保存：把校验通过的数据封装成 Student 实体。
        Student student = new Student();
        student.setStudentId(studentId);
        student.setUsername(username);
        student.setPassword(encodedPassword);
        student.setRealName(realName);
        student.setEmail(email);
        student.setPhone(phone);
        student.setBirthday(birthday);
        student.setRegisterTime(LocalDateTime.now());

        // 调用 JPA 仓库保存到数据库。
        studentRepository.save(student);

        return Result.success("注册成功");
    }
}
