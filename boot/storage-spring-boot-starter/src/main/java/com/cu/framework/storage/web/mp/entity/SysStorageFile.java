package com.cu.framework.storage.web.mp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.spring.activerecord.Model;
import java.io.Serializable;

/**
 * <p>
 * 文件存储
 * </p>
 *
 * @author kewen
 * @since 2023-06-20
 */
@TableName("sys_storage_file")
public class SysStorageFile extends Model<SysStorageFile> {
    /**
     * 序列化版本号
     */
    private static final long serialVersionUID = 1L;
    /**
     * 主键，自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 文件名
     */
    @TableField("file_name")
    private String fileName;
    /**
     * 存储的key值
     */
    @TableField("file_key")
    private String fileKey;
    /**
     * 文件类型
     */
    @TableField("mime_type")
    private String mimeType;
    /**
     * 文件大小
     */
    @TableField("size")
    private Long size;
    /**
     * 0-等待上传 1-上传中 2-完成 3-失败
     */
    @TableField("status")
    private Integer status;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    /**
     * 主键，自增
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 文件名
     */
    public String getFileName() {
        return this.fileName;
    }

    /**
     * 存储的key值
     */
    public String getFileKey() {
        return this.fileKey;
    }

    /**
     * 文件类型
     */
    public String getMimeType() {
        return this.mimeType;
    }

    /**
     * 文件大小
     */
    public Long getSize() {
        return this.size;
    }

    /**
     * 0-等待上传 1-上传中 2-完成 3-失败
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 主键，自增
     * @return {@code this}.
     */
    public SysStorageFile setId(final Long id) {
        this.id = id;
        return this;
    }

    /**
     * 文件名
     * @return {@code this}.
     */
    public SysStorageFile setFileName(final String fileName) {
        this.fileName = fileName;
        return this;
    }

    /**
     * 存储的key值
     * @return {@code this}.
     */
    public SysStorageFile setFileKey(final String fileKey) {
        this.fileKey = fileKey;
        return this;
    }

    /**
     * 文件类型
     * @return {@code this}.
     */
    public SysStorageFile setMimeType(final String mimeType) {
        this.mimeType = mimeType;
        return this;
    }

    /**
     * 文件大小
     * @return {@code this}.
     */
    public SysStorageFile setSize(final Long size) {
        this.size = size;
        return this;
    }

    /**
     * 0-等待上传 1-上传中 2-完成 3-失败
     * @return {@code this}.
     */
    public SysStorageFile setStatus(final Integer status) {
        this.status = status;
        return this;
    }

    @Override
    public String toString() {
        return "SysStorageFile(id=" + this.getId() + ", fileName=" + this.getFileName() + ", fileKey=" + this.getFileKey() + ", mimeType=" + this.getMimeType() + ", size=" + this.getSize() + ", status=" + this.getStatus() + ")";
    }
}
