package io.github.zhengarkdawn.common.exception;

import io.github.zhengarkdawn.common.result.ResultCodeEnum;
import lombok.Getter;

import java.io.Serial;

/**
 * 业务异常类。可向调用方展示的业务异常，提示信息中不得包含内部异常详情。
 */
@Getter
public class BizException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final int code;

    public BizException(String message) {
        this(ResultCodeEnum.FAIL, message);
    }

    public BizException(ResultCodeEnum resultCode) {
        this(resultCode, resultCode.getMessage());
    }

    public BizException(ResultCodeEnum resultCode, String message) {
        this(resultCode.getCode(), message);
    }

    public BizException(int code, String message) {
        super(message);
        if (code == ResultCodeEnum.SUCCESS.getCode()) {
            throw new IllegalArgumentException("业务异常不能使用成功状态码");
        }
        this.code = code;
    }
}
