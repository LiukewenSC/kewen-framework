package com.cu.framework.sample.authcore.entity;

/**
 * 副作用证据表 demo_execution_log 的行。
 * <p>
 * 受管辖的写方法第一行往这里插一条；判定拒绝发生在方法体之前，
 * 所以"没有新增行"就是"方法体没执行"的直接证据，比只看响应码可靠
 *
 * @author kewen
 * @since 2026-10-20
 */
public class ExecutionLog {
    /**
     * 主键
     */
    private Long pk;
    /**
     * 被调用的接口标识
     */
    private String apiKey;
    /**
     * 本次涉及的业务数据ID，仅作记录
     */
    private String bizDataId;
    /**
     * 备注
     */
    private String memo;
    /**
     * 记录时间
     */
    private String createTime;
    public ExecutionLog() {
    }

    /**
     * 主键
     */
    public Long getPk() {
        return this.pk;
    }

    /**
     * 被调用的接口标识
     */
    public String getApiKey() {
        return this.apiKey;
    }

    /**
     * 本次涉及的业务数据ID，仅作记录
     */
    public String getBizDataId() {
        return this.bizDataId;
    }

    /**
     * 备注
     */
    public String getMemo() {
        return this.memo;
    }

    /**
     * 记录时间
     */
    public String getCreateTime() {
        return this.createTime;
    }

    /**
     * 主键
     */
    public void setPk(final Long pk) {
        this.pk = pk;
    }

    /**
     * 被调用的接口标识
     */
    public void setApiKey(final String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * 本次涉及的业务数据ID，仅作记录
     */
    public void setBizDataId(final String bizDataId) {
        this.bizDataId = bizDataId;
    }

    /**
     * 备注
     */
    public void setMemo(final String memo) {
        this.memo = memo;
    }

    /**
     * 记录时间
     */
    public void setCreateTime(final String createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExecutionLog)) return false;
        final ExecutionLog other = (ExecutionLog) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$pk = this.getPk();
        final Object other$pk = other.getPk();
        if (this$pk == null ? other$pk != null : !this$pk.equals(other$pk)) return false;
        final Object this$apiKey = this.getApiKey();
        final Object other$apiKey = other.getApiKey();
        if (this$apiKey == null ? other$apiKey != null : !this$apiKey.equals(other$apiKey)) return false;
        final Object this$bizDataId = this.getBizDataId();
        final Object other$bizDataId = other.getBizDataId();
        if (this$bizDataId == null ? other$bizDataId != null : !this$bizDataId.equals(other$bizDataId)) return false;
        final Object this$memo = this.getMemo();
        final Object other$memo = other.getMemo();
        if (this$memo == null ? other$memo != null : !this$memo.equals(other$memo)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof ExecutionLog;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $pk = this.getPk();
        result = result * PRIME + ($pk == null ? 43 : $pk.hashCode());
        final Object $apiKey = this.getApiKey();
        result = result * PRIME + ($apiKey == null ? 43 : $apiKey.hashCode());
        final Object $bizDataId = this.getBizDataId();
        result = result * PRIME + ($bizDataId == null ? 43 : $bizDataId.hashCode());
        final Object $memo = this.getMemo();
        result = result * PRIME + ($memo == null ? 43 : $memo.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExecutionLog(pk=" + this.getPk() + ", apiKey=" + this.getApiKey() + ", bizDataId=" + this.getBizDataId() + ", memo=" + this.getMemo() + ", createTime=" + this.getCreateTime() + ")";
    }
}
