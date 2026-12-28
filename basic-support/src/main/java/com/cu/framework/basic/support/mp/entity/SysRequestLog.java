package com.cu.framework.basic.support.mp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.spring.activerecord.Model;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 请求日志记录器
 * </p>
 *
 * @author kewen
 * @since 2023-04-26
 */
@TableName("sys_request_log")
public class SysRequestLog extends Model<SysRequestLog> {
    private static final long serialVersionUID = 1L;
    /**
     * 主键 ID，数据库自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 用户id
     */
    @TableField("user_id")
    private Long userId;
    /**
     * 用户姓名
     */
    @TableField("user_name")
    private String userName;
    /**
     * API路径
     */
    @TableField("api_path")
    private String api_path;
    /**
     * 请求方式
     */
    @TableField("method")
    private String method;
    /**
     * 请求持续时间
     */
    @TableField("millisecond")
    private Integer millisecond;
    /**
     * IP地址
     */
    @TableField("ip_address")
    private String ipAddress;
    /**
     * IP地址描述
     */
    @TableField("ip_comment")
    private String ipComment;
    /**
     * 请求param参数
     */
    @TableField("params")
    private String params;
    /**
     * 请求body参数
     */
    @TableField("body")
    private String body;
    /**
     * 状态成功失败
     */
    @TableField("status")
    private Integer status;
    /**
     * 请求跟踪号
     */
    @TableField("trace_id")
    private String traceId;
    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
    /**
     * 修改时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 返回本实体的主键值，供 MyBatis-Plus ActiveRecord 模式（Model 的 insert/updateById 等方法）定位记录
     * @return 主键 ID
     */
    @Override
    public Serializable pkVal() {
        return this.id;
    }

    /**
     * 主键 ID，数据库自增
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 用户id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 用户姓名
     */
    public String getUserName() {
        return this.userName;
    }

    /**
     * API路径
     */
    public String getApi_path() {
        return this.api_path;
    }

    /**
     * 请求方式
     */
    public String getMethod() {
        return this.method;
    }

    /**
     * 请求持续时间
     */
    public Integer getMillisecond() {
        return this.millisecond;
    }

    /**
     * IP地址
     */
    public String getIpAddress() {
        return this.ipAddress;
    }

    /**
     * IP地址描述
     */
    public String getIpComment() {
        return this.ipComment;
    }

    /**
     * 请求param参数
     */
    public String getParams() {
        return this.params;
    }

    /**
     * 请求body参数
     */
    public String getBody() {
        return this.body;
    }

    /**
     * 状态成功失败
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 请求跟踪号
     */
    public String getTraceId() {
        return this.traceId;
    }

    /**
     * 创建时间
     */
    public LocalDateTime getCreateTime() {
        return this.createTime;
    }

    /**
     * 修改时间
     */
    public LocalDateTime getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 主键 ID，数据库自增
     * @return {@code this}.
     */
    public SysRequestLog setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 用户id
     * @return {@code this}.
     */
    public SysRequestLog setUserId(final Long userId) {
        this.userId = userId;
        return this;
    }

    /**
     * 用户姓名
     * @return {@code this}.
     */
    public SysRequestLog setUserName(final String userName) {
        this.userName = userName;
        return this;
    }

    /**
     * API路径
     * @return {@code this}.
     */
    public SysRequestLog setApi_path(final String api_path) {
        this.api_path = api_path;
        return this;
    }

    /**
     * 请求方式
     * @return {@code this}.
     */
    public SysRequestLog setMethod(final String method) {
        this.method = method;
        return this;
    }

    /**
     * 请求持续时间
     * @return {@code this}.
     */
    public SysRequestLog setMillisecond(final Integer millisecond) {
        this.millisecond = millisecond;
        return this;
    }

    /**
     * IP地址
     * @return {@code this}.
     */
    public SysRequestLog setIpAddress(final String ipAddress) {
        this.ipAddress = ipAddress;
        return this;
    }

    /**
     * IP地址描述
     * @return {@code this}.
     */
    public SysRequestLog setIpComment(final String ipComment) {
        this.ipComment = ipComment;
        return this;
    }

    /**
     * 请求param参数
     * @return {@code this}.
     */
    public SysRequestLog setParams(final String params) {
        this.params = params;
        return this;
    }

    /**
     * 请求body参数
     * @return {@code this}.
     */
    public SysRequestLog setBody(final String body) {
        this.body = body;
        return this;
    }

    /**
     * 状态成功失败
     * @return {@code this}.
     */
    public SysRequestLog setStatus(final Integer status) {
        this.status = status;
        return this;
    }

    /**
     * 请求跟踪号
     * @return {@code this}.
     */
    public SysRequestLog setTraceId(final String traceId) {
        this.traceId = traceId;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public SysRequestLog setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    /**
     * 修改时间
     * @return {@code this}.
     */
    public SysRequestLog setUpdateTime(final LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public String toString() {
        return "SysRequestLog(id=" + this.getId() + ", userId=" + this.getUserId() + ", userName=" + this.getUserName() + ", api_path=" + this.getApi_path() + ", method=" + this.getMethod() + ", millisecond=" + this.getMillisecond() + ", ipAddress=" + this.getIpAddress() + ", ipComment=" + this.getIpComment() + ", params=" + this.getParams() + ", body=" + this.getBody() + ", status=" + this.getStatus() + ", traceId=" + this.getTraceId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
