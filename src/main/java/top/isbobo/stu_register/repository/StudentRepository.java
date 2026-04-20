package top.isbobo.stu_register.repository;

import top.isbobo.stu_register.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 学生数据访问层。
 * 继承 JpaRepository 后，Spring Data JPA 会自动提供增删改查能力。
 */
public interface StudentRepository extends JpaRepository<Student, Long> {

    /** 判断学号是否已经存在。 */
    boolean existsByStudentId(String studentId);

    /** 判断用户名是否已经存在。 */
    boolean existsByUsername(String username);

    /** 判断邮箱是否已经存在。 */
    boolean existsByEmail(String email);

    /** 判断手机号是否已经存在。 */
    boolean existsByPhone(String phone);
}
