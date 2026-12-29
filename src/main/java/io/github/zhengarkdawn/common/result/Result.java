package io.github.zhengarkdawn.common.result;

/**
 * 统一接口响应体
 *
 * @param code    业务状态码，0 表示成功
 * @param message 响应提示信息
 * @param data    响应数据
 * @param <T>     响应数据类型
 */
public record Result<T>(int code, String message, T data) {

    /**
     * 操作成功，无返回数据
     */
    public static <T> Result<T> ok() {
        return ok(null);
    }

    /**
     * 操作成功，返回业务数据
     */
    public static <T> Result<T> ok(T data) {
        return new Result<>(
                ResultCodeEnum.SUCCESS.getCode(),
                ResultCodeEnum.SUCCESS.getMessage(),
                data
        );
    }

    /**
     * 操作失败，使用默认失败码及提示信息
     */
    public static <T> Result<T> fail() {
        return fail(ResultCodeEnum.FAIL);
    }

    /**
     * 操作失败，使用默认失败码
     */
    public static <T> Result<T> fail(String message) {
        return fail(ResultCodeEnum.FAIL, message);
    }

    /**
     * 操作失败，使用预定义的业务状态码及提示信息
     */
    public static <T> Result<T> fail(ResultCodeEnum resultCode) {
        return fail(resultCode, resultCode.getMessage());
    }

    /**
     * 操作失败，使用预定义的业务状态码及自定义提示信息
     */
    public static <T> Result<T> fail(ResultCodeEnum resultCode, String message) {
        return fail(resultCode.getCode(), message);
    }

    /**
     * 操作失败，支持业务模块自定义错误码
     */
    public static <T> Result<T> fail(int code, String message) {
        if (code == ResultCodeEnum.SUCCESS.getCode()) {
            throw new IllegalArgumentException("失败响应不能使用成功状态码");
        }
        return new Result<>(code, message, null);
    }
}
