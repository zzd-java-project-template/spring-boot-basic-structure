package io.github.zhengarkdawn.common.exception;

import io.github.zhengarkdawn.common.constant.TraceConstants;
import io.github.zhengarkdawn.common.result.Result;
import io.github.zhengarkdawn.common.result.ResultCodeEnum;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * 全局异常处理器。负责统一捕获和处理 Spring MVC 请求过程中抛出的异常。
 * 将 MVC 异常转换为统一响应，内部异常详情仅记录在服务端。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ResponseEntity<Result<Void>> handleBusiness(BizException exception) {
        int code = exception.getCode();
        log.warn("业务异常 traceId={} code={} message={}", MDC.get(TraceConstants.MDC_KEY), code, exception.getMessage());
        HttpStatus status = HttpStatus.resolve(code);
        if (status == null || !status.isError()) {
            status = HttpStatus.BAD_REQUEST;
        }
        return ResponseEntity.status(status).body(Result.fail(code, exception.getMessage()));
    }

    // @Valid 请求体抛出的 MethodArgumentNotValidException 也继承 BindException。
    @ExceptionHandler(BindException.class)
    public ResponseEntity<Result<Void>> handleBinding(BindException exception) {
        FieldError fieldError = exception.getFieldError();
        if (fieldError != null) {
            if (fieldError.isBindingFailure()) {
                return invalidParameter("请求参数类型错误");
            }
            return invalidParameter(fieldError.getDefaultMessage());
        }
        ObjectError globalError = exception.getGlobalError();
        if (globalError != null) {
            return invalidParameter(globalError.getDefaultMessage());
        }
        return invalidParameter(ResultCodeEnum.PARAM_ERROR.getMessage());
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<Result<Void>> handleMethodValidation(HandlerMethodValidationException exception) {
        if (exception.isForReturnValue()) {
            return systemError(exception);
        }
        return invalidParameter(exception.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .filter(StringUtils::hasText)
                .findFirst()
                .orElse(null));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<Void>> handleConstraint(ConstraintViolationException exception) {
        return invalidParameter(exception.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .filter(StringUtils::hasText)
                .findFirst()
                .orElse(null));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Result<Void>> handleRequestBody() {
        return invalidParameter("请求体缺失或格式错误");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Result<Void>> handleTypeMismatch() {
        return invalidParameter("请求参数类型错误");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception exception) {
        // 保留 MVC 的客户端错误状态和 Allow 等响应头，避免将 404、405 等误报为 500。
        if (exception instanceof ErrorResponse error && error.getStatusCode().is4xxClientError()) {
            int code = error.getStatusCode().value();
            return ResponseEntity.status(error.getStatusCode()).headers(error.getHeaders())
                    .body(Result.fail(code, ResultCodeEnum.messageFor(code)));
        }
        return systemError(exception);
    }

    private ResponseEntity<Result<Void>> invalidParameter(String message) {
        if (!StringUtils.hasText(message)) {
            message = ResultCodeEnum.PARAM_ERROR.getMessage();
        }
        return ResponseEntity.badRequest().body(Result.fail(ResultCodeEnum.PARAM_ERROR, message));
    }

    private ResponseEntity<Result<Void>> systemError(Exception exception) {
        log.error("系统异常 traceId={}", MDC.get(TraceConstants.MDC_KEY), exception);
        return ResponseEntity.internalServerError().body(Result.fail(ResultCodeEnum.SYSTEM_ERROR));
    }
}
