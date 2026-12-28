package com.cu.framework.basic.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 错误分类日志：固定输出分类标记、请求方法与路径，预期失败不留堆栈，服务端故障保留堆栈
 * @author kewen
 * @since 2026-10-30
 */
public final class ErrorLog {

    private static final Logger logger = LoggerFactory.getLogger(ErrorLog.class);

    private ErrorLog() {
    }

    /**
     * 记录预期内的认证状态提示，不打印堆栈
     */
    public static void info(ErrorType errorType, HttpServletRequest request, String detail) {
        logger.info(line(errorType, request, detail));
    }

    /**
     * 使用占位符记录预期内的认证状态提示，不打印堆栈
     */
    public static void info(ErrorType errorType, HttpServletRequest request, String pattern, Object... args) {
        info(errorType, request, format(pattern, args));
    }

    /**
     * 记录预期内的调用方失败，不打印堆栈
     */
    public static void warn(ErrorType errorType, HttpServletRequest request, String detail) {
        logger.warn(line(errorType, request, detail));
    }

    /**
     * 使用占位符记录预期内的调用方失败，不打印堆栈
     */
    public static void warn(ErrorType errorType, HttpServletRequest request, String pattern, Object... args) {
        warn(errorType, request, format(pattern, args));
    }

    /**
     * 记录服务端故障，保留完整堆栈
     */
    public static void error(ErrorType errorType, HttpServletRequest request, String detail, Throwable throwable) {
        logger.error(line(errorType, request, detail), throwable);
    }

    /**
     * 使用占位符记录服务端故障，保留完整堆栈
     */
    public static void error(ErrorType errorType, HttpServletRequest request, Throwable throwable,
                             String pattern, Object... args) {
        error(errorType, request, format(pattern, args), throwable);
    }

    private static String format(String pattern, Object... args) {
        if (pattern == null || args == null || args.length == 0) {
            return pattern;
        }
        StringBuilder builder = new StringBuilder();
        int start = 0;
        int argIndex = 0;
        while (argIndex < args.length) {
            int placeholder = pattern.indexOf("{}", start);
            if (placeholder < 0) {
                break;
            }
            builder.append(pattern, start, placeholder).append(args[argIndex++]);
            start = placeholder + 2;
        }
        builder.append(pattern, start, pattern.length());
        return builder.toString();
    }

    private static String line(ErrorType errorType, HttpServletRequest request, String detail) {
        String method = request == null ? "-" : request.getMethod();
        String path = request == null ? "-" : request.getRequestURI();
        return "[" + errorType.name() + "] " + method + " " + path + " - " + detail;
    }
}
