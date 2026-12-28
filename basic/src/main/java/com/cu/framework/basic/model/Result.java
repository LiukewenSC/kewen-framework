package com.cu.framework.basic.model;

import com.cu.framework.basic.exception.ErrorType;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @descrpition 返回类
 * @author kewen
 * @since 2022-11-25 13:48
 */
public class Result<T> {
    /**
     * 响应码，成功固定为 200，失败由错误分类或调用方指定
     */
    protected Integer code;
    /**
     * 是否成功，success 工厂方法为 true，failed 工厂方法为 false
     */
    protected Boolean success;
    /**
     * 提示信息，成功固定为"成功"，失败为具体错误信息
     */
    protected String message;
    /**
     * 业务数据
     */
    protected T data;
    /**
     * 错误分类名称，失败响应携带；成功响应不输出
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    protected String errorType;

    /**
     * 构建不带数据的成功返回，code=200，message="成功"
     * @return 成功的 Result
     */
    public static Result<Void> success() {
        Result<Void> result = new Result<>();
        result.code = 200;
        result.success = true;
        result.message = "成功";
        return result;
    }

    /**
     * 构建携带数据的成功返回，code=200，message="成功"
     * @param data 业务数据
     * @param <T> 业务数据类型
     * @return 成功的 Result
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.code = 200;
        result.message = "成功";
        result.success = true;
        result.data = data;
        return result;
    }

    /**
     * 构建指定错误分类的失败返回，HTTP 状态与 code 取自分类，success=false
     * @param errorType 错误分类
     * @param message 错误信息
     * @return 失败的 Result
     */
    public static Result<Void> failed(ErrorType errorType, String message) {
        Result<Void> result = new Result<>();
        result.code = errorType.status();
        result.success = false;
        result.message = message;
        result.errorType = errorType.name();
        return result;
    }

    /**
     * 构建指定错误码的失败返回，success=false
     * @param code 错误码
     * @param message 错误信息
     * @return 失败的 Result
     */
    public static Result<Void> failed(Integer code, String message) {
        Result<Void> result = new Result<>();
        result.code = code;
        result.success = false;
        result.message = message;
        return result;
    }

    /**
     * 构建失败返回，错误码默认 500，success=false
     * @param message 错误信息
     * @return 失败的 Result
     */
    public static Result<Void> failed(String message) {
        Result<Void> result = new Result<>();
        result.code = 500;
        result.success = false;
        result.message = message;
        return result;
    }
    public Result() {
    }

    /**
     * 响应码，成功固定为 200，失败由错误分类或调用方指定
     */
    public Integer getCode() {
        return this.code;
    }

    /**
     * 是否成功，success 工厂方法为 true，failed 工厂方法为 false
     */
    public Boolean getSuccess() {
        return this.success;
    }

    /**
     * 提示信息，成功固定为"成功"，失败为具体错误信息
     */
    public String getMessage() {
        return this.message;
    }

    /**
     * 业务数据
     */
    public T getData() {
        return this.data;
    }

    /**
     * 错误分类名称，失败响应携带；成功响应不输出
     */
    public String getErrorType() {
        return this.errorType;
    }

    /**
     * 响应码，成功固定为 200，失败由错误分类或调用方指定
     */
    public void setCode(final Integer code) {
        this.code = code;
    }

    /**
     * 是否成功，success 工厂方法为 true，failed 工厂方法为 false
     */
    public void setSuccess(final Boolean success) {
        this.success = success;
    }

    /**
     * 提示信息，成功固定为"成功"，失败为具体错误信息
     */
    public void setMessage(final String message) {
        this.message = message;
    }

    /**
     * 业务数据
     */
    public void setData(final T data) {
        this.data = data;
    }

    /**
     * 错误分类名称，失败响应携带；成功响应不输出
     */
    public void setErrorType(final String errorType) {
        this.errorType = errorType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof Result)) return false;
        final Result<?> other = (Result<?>) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$code = this.getCode();
        final Object other$code = other.getCode();
        if (this$code == null ? other$code != null : !this$code.equals(other$code)) return false;
        final Object this$success = this.getSuccess();
        final Object other$success = other.getSuccess();
        if (this$success == null ? other$success != null : !this$success.equals(other$success)) return false;
        final Object this$message = this.getMessage();
        final Object other$message = other.getMessage();
        if (this$message == null ? other$message != null : !this$message.equals(other$message)) return false;
        final Object this$data = this.getData();
        final Object other$data = other.getData();
        if (this$data == null ? other$data != null : !this$data.equals(other$data)) return false;
        final Object this$errorType = this.getErrorType();
        final Object other$errorType = other.getErrorType();
        if (this$errorType == null ? other$errorType != null : !this$errorType.equals(other$errorType)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof Result;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $code = this.getCode();
        result = result * PRIME + ($code == null ? 43 : $code.hashCode());
        final Object $success = this.getSuccess();
        result = result * PRIME + ($success == null ? 43 : $success.hashCode());
        final Object $message = this.getMessage();
        result = result * PRIME + ($message == null ? 43 : $message.hashCode());
        final Object $data = this.getData();
        result = result * PRIME + ($data == null ? 43 : $data.hashCode());
        final Object $errorType = this.getErrorType();
        result = result * PRIME + ($errorType == null ? 43 : $errorType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "Result(code=" + this.getCode() + ", success=" + this.getSuccess() + ", message=" + this.getMessage() + ", data=" + this.getData() + ", errorType=" + this.getErrorType() + ")";
    }
}
