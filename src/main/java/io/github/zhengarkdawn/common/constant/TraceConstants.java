package io.github.zhengarkdawn.common.constant;

/**
 * 请求追踪在 HTTP 和日志中的标识。
 */
public final class TraceConstants {

    public static final String HEADER_NAME = "X-Trace-Id";
    public static final String MDC_KEY = "traceId";

    private TraceConstants() {
    }
}
