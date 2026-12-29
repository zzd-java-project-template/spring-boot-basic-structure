package io.github.zhengarkdawn.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一响应业务状态码
 */
@Getter
@AllArgsConstructor
public enum ResultCodeEnum {

    SUCCESS(0, "操作成功"),
    FAIL(1, "操作失败"),
    PARAM_ERROR(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无操作权限"),
    NOT_FOUND(404, "请求的资源不存在"),
    SYSTEM_ERROR(500, "系统繁忙，请稍后重试");

    private final int code;

    private final String message;

}
