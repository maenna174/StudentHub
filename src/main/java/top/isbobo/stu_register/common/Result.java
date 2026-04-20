package top.isbobo.stu_register.common;

import lombok.Data;

/**
 * 统一接口返回结果。
 * 前后端交互时统一使用 code、message、data 三个字段表达请求结果。
 */
@Data
public class Result<T> {

    /** 业务状态码，200 表示成功，其他值表示失败。 */
    private Integer code;

    /** 返回给前端展示或判断的提示信息。 */
    private String message;

    /** 接口返回的数据主体，类型由调用方决定。 */
    private T data;

    /** 无参构造方法，供框架序列化/反序列化使用。 */
    public Result() {
    }

    /** 创建完整的返回结果对象。 */
    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /** 返回成功结果，并携带数据。 */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    /** 返回成功结果，不携带数据。 */
    public static <T> Result<T> success(String message) {
        return new Result<>(200, message, null);
    }

    /** 返回失败结果，可自定义错误码。 */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    /** 返回通用失败结果，默认错误码为 400。 */
    public static <T> Result<T> error(String message) {
        return new Result<>(400, message, null);
    }
}
