package com.cu.framework.basic.logger.request;

import java.util.Map;

/**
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
     * query 参数序列化后的 JSON 字符串，无参数时为 null
     */
    protected String params;
    /**
     * 请求体 JSON 解析后的对象（一般为 Map），无 body 或不支持解析时为 null
     */
    protected Object body;
    /**
     * 客户端 IP
     */
    protected String ip;
    /**
     * 全部请求头，key 为请求头名称
     */
    protected Map<String, String> headers;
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
     * query 参数序列化后的 JSON 字符串，无参数时为 null
     */
    public String getParams() {
        return this.params;
    }

    /**
     * 请求体 JSON 解析后的对象（一般为 Map），无 body 或不支持解析时为 null
     */
    public Object getBody() {
        return this.body;
    }

    /**
     * 客户端 IP
     */
    public String getIp() {
        return this.ip;
    }

    /**
     * 全部请求头，key 为请求头名称
     */
    public Map<String, String> getHeaders() {
        return this.headers;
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
     * query 参数序列化后的 JSON 字符串，无参数时为 null
     * @return {@code this}.
     */
    public RequestLogger setParams(final String params) {
        this.params = params;
        return this;
    }

    /**
     * 请求体 JSON 解析后的对象（一般为 Map），无 body 或不支持解析时为 null
     * @return {@code this}.
     */
    public RequestLogger setBody(final Object body) {
        this.body = body;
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
     * 全部请求头，key 为请求头名称
     * @return {@code this}.
     */
    public RequestLogger setHeaders(final Map<String, String> headers) {
        this.headers = headers;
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
        final Object this$params = this.getParams();
        final Object other$params = other.getParams();
        if (this$params == null ? other$params != null : !this$params.equals(other$params)) return false;
        final Object this$body = this.getBody();
        final Object other$body = other.getBody();
        if (this$body == null ? other$body != null : !this$body.equals(other$body)) return false;
        final Object this$ip = this.getIp();
        final Object other$ip = other.getIp();
        if (this$ip == null ? other$ip != null : !this$ip.equals(other$ip)) return false;
        final Object this$headers = this.getHeaders();
        final Object other$headers = other.getHeaders();
        if (this$headers == null ? other$headers != null : !this$headers.equals(other$headers)) return false;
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
        final Object $params = this.getParams();
        result = result * PRIME + ($params == null ? 43 : $params.hashCode());
        final Object $body = this.getBody();
        result = result * PRIME + ($body == null ? 43 : $body.hashCode());
        final Object $ip = this.getIp();
        result = result * PRIME + ($ip == null ? 43 : $ip.hashCode());
        final Object $headers = this.getHeaders();
        result = result * PRIME + ($headers == null ? 43 : $headers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "RequestLogger(traceId=" + this.getTraceId() + ", url=" + this.getUrl() + ", method=" + this.getMethod() + ", params=" + this.getParams() + ", body=" + this.getBody() + ", ip=" + this.getIp() + ", headers=" + this.getHeaders() + ", execMillisecond=" + this.getExecMillisecond() + ")";
    }
}
