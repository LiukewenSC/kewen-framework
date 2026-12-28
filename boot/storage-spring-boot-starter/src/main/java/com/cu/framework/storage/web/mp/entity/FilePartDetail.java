package com.cu.framework.storage.web.mp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.spring.activerecord.Model;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 文件分片信息表，仅在手动分片上传时使用
 * </p>
 *
 * @author kewen
 * @since 2024-09-30
 */
@TableName("file_part_detail")
public class FilePartDetail extends Model<FilePartDetail> {
    /**
     * 序列化版本号
     */
    private static final long serialVersionUID = 1L;
    /**
     * 分片id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private String id;
    /**
     * 存储平台
     */
    @TableField("platform")
    private String platform;
    /**
     * 上传ID，仅在手动分片上传时使用
     */
    @TableField("upload_id")
    private String uploadId;
    /**
     * 分片 ETag
     */
    @TableField("e_tag")
    private String eTag;
    /**
     * 分片号。每一个上传的分片都有一个分片号，一般情况下取值范围是1~10000
     */
    @TableField("part_number")
    private Integer partNumber;
    /**
     * 文件大小，单位字节
     */
    @TableField("part_size")
    private Long partSize;
    /**
     * 哈希信息
     */
    @TableField("hash_info")
    private String hashInfo;
    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    /**
     * 分片id
     */
    public String getId() {
        return this.id;
    }

    /**
     * 存储平台
     */
    public String getPlatform() {
        return this.platform;
    }

    /**
     * 上传ID，仅在手动分片上传时使用
     */
    public String getUploadId() {
        return this.uploadId;
    }

    /**
     * 分片 ETag
     */
    public String getETag() {
        return this.eTag;
    }

    /**
     * 分片号。每一个上传的分片都有一个分片号，一般情况下取值范围是1~10000
     */
    public Integer getPartNumber() {
        return this.partNumber;
    }

    /**
     * 文件大小，单位字节
     */
    public Long getPartSize() {
        return this.partSize;
    }

    /**
     * 哈希信息
     */
    public String getHashInfo() {
        return this.hashInfo;
    }

    /**
     * 创建时间
     */
    public LocalDateTime getCreateTime() {
        return this.createTime;
    }

    /**
     * 分片id
     * @return {@code this}.
     */
    public FilePartDetail setId(final String id) {
        this.id = id;
        return this;
    }

    /**
     * 存储平台
     * @return {@code this}.
     */
    public FilePartDetail setPlatform(final String platform) {
        this.platform = platform;
        return this;
    }

    /**
     * 上传ID，仅在手动分片上传时使用
     * @return {@code this}.
     */
    public FilePartDetail setUploadId(final String uploadId) {
        this.uploadId = uploadId;
        return this;
    }

    /**
     * 分片 ETag
     * @return {@code this}.
     */
    public FilePartDetail setETag(final String eTag) {
        this.eTag = eTag;
        return this;
    }

    /**
     * 分片号。每一个上传的分片都有一个分片号，一般情况下取值范围是1~10000
     * @return {@code this}.
     */
    public FilePartDetail setPartNumber(final Integer partNumber) {
        this.partNumber = partNumber;
        return this;
    }

    /**
     * 文件大小，单位字节
     * @return {@code this}.
     */
    public FilePartDetail setPartSize(final Long partSize) {
        this.partSize = partSize;
        return this;
    }

    /**
     * 哈希信息
     * @return {@code this}.
     */
    public FilePartDetail setHashInfo(final String hashInfo) {
        this.hashInfo = hashInfo;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public FilePartDetail setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    @Override
    public String toString() {
        return "FilePartDetail(id=" + this.getId() + ", platform=" + this.getPlatform() + ", uploadId=" + this.getUploadId() + ", eTag=" + this.getETag() + ", partNumber=" + this.getPartNumber() + ", partSize=" + this.getPartSize() + ", hashInfo=" + this.getHashInfo() + ", createTime=" + this.getCreateTime() + ")";
    }
}
