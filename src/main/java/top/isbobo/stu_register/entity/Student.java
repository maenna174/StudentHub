package top.isbobo.stu_register.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生实体类。
 * 该类通过 JPA 注解映射到数据库中的 student 表。
 */
@Data
@Entity
@Table(name = "student")
public class Student {

    /** 主键 ID，由数据库自增生成。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 学号，不能为空且不能重复。 */
    @Column(name = "student_id", nullable = false, unique = true, length = 8)
    private String studentId;

    /** 登录用户名，不能为空且不能重复。 */
    @Column(nullable = false, unique = true, length = 16)
    private String username;

    /** 加密后的密码，不保存明文密码。 */
    @Column(nullable = false, length = 255)
    private String password;

    /** 真实姓名。 */
    @Column(name = "real_name", nullable = false, length = 10)
    private String realName;

    /** 邮箱地址，不能为空且不能重复。 */
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /** 手机号，不能为空且不能重复。 */
    @Column(nullable = false, unique = true, length = 11)
    private String phone;

    /** 出生日期，用于计算年龄。 */
    @Column(nullable = false)
    private LocalDate birthday;

    /** 注册时间，保存用户注册成功的时间点。 */
    @Column(name = "register_time", nullable = false)
    private LocalDateTime registerTime;
}
