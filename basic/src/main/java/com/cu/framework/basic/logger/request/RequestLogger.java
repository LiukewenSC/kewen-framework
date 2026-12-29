package com.cu.framework.basic.logger.request;

/**
 * 请求日志元数据，仅包含请求的标识与耗时信息，不包含请求头、参数或请求体
 * @author kewen
 * @since 2023-04-26
 */
public class RequestLogger {
    /**
     * 请求的 traceId
     */
    protected String traceId;
    /**
     * 请求路径（URI）
     */
    protected String url;
    /**
     * 请求方法，如 GET、POST
     */
    protected String method;
    /**
     * 客户端 IP
     */
    protected String ip;
    /**
     * 执行时间
     */
    protected int execMillisecond;
    public RequestLogger() {
    }

    /**
     * 请求的 traceId
     */
    public String getTraceId() {
        return this.traceId;
    }

    /**
     * 请求路径（URI）
     */
    public String getUrl() {
        return this.url;
    }

    /**
     * 请求方法，如 GET、POST
     */
    public String getMethod() {
        return this.method;
    }

    /**
     * 客户端 IP
     */
    public String getIp() {
        return this.ip;
    }

    /**
     * 执行时间
     */
    public int getExecMillisecond() {
        return this.execMillisecond;
    }

    /**
     * 请求的 traceId
     * @return {@code this}.
     */
    public RequestLogger setTraceId(final String traceId) {
        this.traceId = traceId;
        return this;
    }

    /**
     * 请求路径（URI）
     * @return {@code this}.
     */
    public RequestLogger setUrl(final String url) {
        this.url = url;
        return this;
    }

    /**
     * 请求方法，如 GET、POST
     * @return {@code this}.
     */
    public RequestLogger setMethod(final String method) {
        this.method = method;
        return this;
    }

    /**
     * 客户端 IP
     * @return {@code this}.
     */
    public RequestLogger setIp(final String ip) {
        this.ip = ip;
        return this;
    }

    /**
     * 执行时间
     * @return {@code this}.
     */
    public RequestLogger setExecMillisecond(final int execMillisecond) {
        this.execMillisecond = execMillisecond;
        return this;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof RequestLogger)) return false;
        final RequestLogger other = (RequestLogger) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getExecMillisecond() != other.getExecMillisecond()) return false;
        final Object this$traceId = this.getTraceId();
        final Object other$traceId = other.getTraceId();
        if (this$traceId == null ? other$traceId != null : !this$traceId.equals(other$traceId)) return false;
        final Object this$url = this.getUrl();
        final Object other$url = other.getUrl();
        if (this$url == null ? other$url != null : !this$url.equals(other$url)) return false;
        final Object this$method = this.getMethod();
        final Object other$method = other.getMethod();
        if (this$method == null ? other$method != null : !this$method.equals(other$method)) return false;
        final Object this$ip = this.getIp();
        final Object other$ip = other.getIp();
        if (this$ip == null ? other$ip != null : !this$ip.equals(other$ip)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof RequestLogger;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getExecMillisecond();
        final Object $traceId = this.getTraceId();
        result = result * PRIME + ($traceId == null ? 43 : $traceId.hashCode());
        final Object $url = this.getUrl();
        result = result * PRIME + ($url == null ? 43 : $url.hashCode());
        final Object $method = this.getMethod();
        result = result * PRIME + ($method == null ? 43 : $method.hashCode());
        final Object $ip = this.getIp();
        result = result * PRIME + ($ip == null ? 43 : $ip.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "RequestLogger(traceId=" + this.getTraceId() + ", url=" + this.getUrl() + ", method=" + this.getMethod() + ", ip=" + this.getIp() + ", execMillisecond=" + this.getExecMillisecond() + ")";
    }
}
