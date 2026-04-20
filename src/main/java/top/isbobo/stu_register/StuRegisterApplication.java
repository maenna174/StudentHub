package top.isbobo.stu_register;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 学生注册系统的 Spring Boot 启动类。
 * @SpringBootApplication 会自动开启组件扫描、自动配置和配置类能力。
 */
@SpringBootApplication
public class StuRegisterApplication {

    /**
     * 项目入口方法，启动内嵌 Tomcat 并加载 Spring 容器。
     */
    public static void main(String[] args) {
        SpringApplication.run(StuRegisterApplication.class, args);
    }

}
