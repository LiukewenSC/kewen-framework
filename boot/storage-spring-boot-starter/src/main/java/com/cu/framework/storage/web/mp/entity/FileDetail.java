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
 * 文件记录表
 * </p>
 *
 * @author kewen
 * @since 2024-09-30
 */
@TableName("file_detail")
public class FileDetail extends Model<FileDetail> {
    /**
     * 序列化版本号
     */
    private static final long serialVersionUID = 1L;
    /**
     * 文件id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private String id;
    /**
     * 文件访问地址
     */
    @TableField("url")
    private String url;
    /**
     * 文件大小，单位字节
     */
    @TableField("size")
    private Long size;
    /**
     * 文件名称
     */
    @TableField("filename")
    private String filename;
    /**
     * 原始文件名
     */
    @TableField("original_filename")
    private String originalFilename;
    /**
     * 基础存储路径
     */
    @TableField("base_path")
    private String basePath;
    /**
     * 存储路径
     */
    @TableField("path")
    private String path;
    /**
     * 文件扩展名
     */
    @TableField("ext")
    private String ext;
    /**
     * MIME类型
     */
    @TableField("content_type")
    private String contentType;
    /**
     * 存储平台
     */
    @TableField("platform")
    private String platform;
    /**
     * 缩略图访问路径
     */
    @TableField("th_url")
    private String thUrl;
    /**
     * 缩略图名称
     */
    @TableField("th_filename")
    private String thFilename;
    /**
     * 缩略图大小，单位字节
     */
    @TableField("th_size")
    private Long thSize;
    /**
     * 缩略图MIME类型
     */
    @TableField("th_content_type")
    private String thContentType;
    /**
     * 文件所属对象id
     */
    @TableField("object_id")
    private String objectId;
    /**
     * 文件所属对象类型，例如用户头像，评价图片
     */
    @TableField("object_type")
    private String objectType;
    /**
     * 文件元数据
     */
    @TableField("metadata")
    private String metadata;
    /**
     * 文件用户元数据
     */
    @TableField("user_metadata")
    private String userMetadata;
    /**
     * 缩略图元数据
     */
    @TableField("th_metadata")
    private String thMetadata;
    /**
     * 缩略图用户元数据
     */
    @TableField("th_user_metadata")
    private String thUserMetadata;
    /**
     * 附加属性
     */
    @TableField("attr")
    private String attr;
    /**
     * 文件ACL
     */
    @TableField("file_acl")
    private String fileAcl;
    /**
     * 缩略图文件ACL
     */
    @TableField("th_file_acl")
    private String thFileAcl;
    /**
     * 哈希信息
     */
    @TableField("hash_info")
    private String hashInfo;
    /**
     * 上传ID，仅在手动分片上传时使用
     */
    @TableField("upload_id")
    private String uploadId;
    /**
     * 上传状态，仅在手动分片上传时使用，1：初始化完成，2：上传完成
     */
    @TableField("upload_status")
    private Integer uploadStatus;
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
     * 文件id
     */
    public String getId() {
        return this.id;
    }

    /**
     * 文件访问地址
     */
    public String getUrl() {
        return this.url;
    }

    /**
     * 文件大小，单位字节
     */
    public Long getSize() {
        return this.size;
    }

    /**
     * 文件名称
     */
    public String getFilename() {
        return this.filename;
    }

    /**
     * 原始文件名
     */
    public String getOriginalFilename() {
        return this.originalFilename;
    }

    /**
     * 基础存储路径
     */
    public String getBasePath() {
        return this.basePath;
    }

    /**
     * 存储路径
     */
    public String getPath() {
        return this.path;
    }

    /**
     * 文件扩展名
     */
    public String getExt() {
        return this.ext;
    }

    /**
     * MIME类型
     */
    public String getContentType() {
        return this.contentType;
    }

    /**
     * 存储平台
     */
    public String getPlatform() {
        return this.platform;
    }

    /**
     * 缩略图访问路径
     */
    public String getThUrl() {
        return this.thUrl;
    }

    /**
     * 缩略图名称
     */
    public String getThFilename() {
        return this.thFilename;
    }

    /**
     * 缩略图大小，单位字节
     */
    public Long getThSize() {
        return this.thSize;
    }

    /**
     * 缩略图MIME类型
     */
    public String getThContentType() {
        return this.thContentType;
    }

    /**
     * 文件所属对象id
     */
    public String getObjectId() {
        return this.objectId;
    }

    /**
     * 文件所属对象类型，例如用户头像，评价图片
     */
    public String getObjectType() {
        return this.objectType;
    }

    /**
     * 文件元数据
     */
    public String getMetadata() {
        return this.metadata;
    }

    /**
     * 文件用户元数据
     */
    public String getUserMetadata() {
        return this.userMetadata;
    }

    /**
     * 缩略图元数据
     */
    public String getThMetadata() {
        return this.thMetadata;
    }

    /**
     * 缩略图用户元数据
     */
    public String getThUserMetadata() {
        return this.thUserMetadata;
    }

    /**
     * 附加属性
     */
    public String getAttr() {
        return this.attr;
    }

    /**
     * 文件ACL
     */
    public String getFileAcl() {
        return this.fileAcl;
    }

    /**
     * 缩略图文件ACL
     */
    public String getThFileAcl() {
        return this.thFileAcl;
    }

    /**
     * 哈希信息
     */
    public String getHashInfo() {
        return this.hashInfo;
    }

    /**
     * 上传ID，仅在手动分片上传时使用
     */
    public String getUploadId() {
        return this.uploadId;
    }

    /**
     * 上传状态，仅在手动分片上传时使用，1：初始化完成，2：上传完成
     */
    public Integer getUploadStatus() {
        return this.uploadStatus;
    }

    /**
     * 创建时间
     */
    public LocalDateTime getCreateTime() {
        return this.createTime;
    }

    /**
     * 文件id
     * @return {@code this}.
     */
    public FileDetail setId(final String id) {
        this.id = id;
        return this;
    }

    /**
     * 文件访问地址
     * @return {@code this}.
     */
    public FileDetail setUrl(final String url) {
        this.url = url;
        return this;
    }

    /**
     * 文件大小，单位字节
     * @return {@code this}.
     */
    public FileDetail setSize(final Long size) {
        this.size = size;
        return this;
    }

    /**
     * 文件名称
     * @return {@code this}.
     */
    public FileDetail setFilename(final String filename) {
        this.filename = filename;
        return this;
    }

    /**
     * 原始文件名
     * @return {@code this}.
     */
    public FileDetail setOriginalFilename(final String originalFilename) {
        this.originalFilename = originalFilename;
        return this;
    }

    /**
     * 基础存储路径
     * @return {@code this}.
     */
    public FileDetail setBasePath(final String basePath) {
        this.basePath = basePath;
        return this;
    }

    /**
     * 存储路径
     * @return {@code this}.
     */
    public FileDetail setPath(final String path) {
        this.path = path;
        return this;
    }

    /**
     * 文件扩展名
     * @return {@code this}.
     */
    public FileDetail setExt(final String ext) {
        this.ext = ext;
        return this;
    }

    /**
     * MIME类型
     * @return {@code this}.
     */
    public FileDetail setContentType(final String contentType) {
        this.contentType = contentType;
        return this;
    }

    /**
     * 存储平台
     * @return {@code this}.
     */
    public FileDetail setPlatform(final String platform) {
        this.platform = platform;
        return this;
    }

    /**
     * 缩略图访问路径
     * @return {@code this}.
     */
    public FileDetail setThUrl(final String thUrl) {
        this.thUrl = thUrl;
        return this;
    }

    /**
     * 缩略图名称
     * @return {@code this}.
     */
    public FileDetail setThFilename(final String thFilename) {
        this.thFilename = thFilename;
        return this;
    }

    /**
     * 缩略图大小，单位字节
     * @return {@code this}.
     */
    public FileDetail setThSize(final Long thSize) {
        this.thSize = thSize;
        return this;
    }

    /**
     * 缩略图MIME类型
     * @return {@code this}.
     */
    public FileDetail setThContentType(final String thContentType) {
        this.thContentType = thContentType;
        return this;
    }

    /**
     * 文件所属对象id
     * @return {@code this}.
     */
    public FileDetail setObjectId(final String objectId) {
        this.objectId = objectId;
        return this;
    }

    /**
     * 文件所属对象类型，例如用户头像，评价图片
     * @return {@code this}.
     */
    public FileDetail setObjectType(final String objectType) {
        this.objectType = objectType;
        return this;
    }

    /**
     * 文件元数据
     * @return {@code this}.
     */
    public FileDetail setMetadata(final String metadata) {
        this.metadata = metadata;
        return this;
    }

    /**
     * 文件用户元数据
     * @return {@code this}.
     */
    public FileDetail setUserMetadata(final String userMetadata) {
        this.userMetadata = userMetadata;
        return this;
    }

    /**
     * 缩略图元数据
     * @return {@code this}.
     */
    public FileDetail setThMetadata(final String thMetadata) {
        this.thMetadata = thMetadata;
        return this;
    }

    /**
     * 缩略图用户元数据
     * @return {@code this}.
     */
    public FileDetail setThUserMetadata(final String thUserMetadata) {
        this.thUserMetadata = thUserMetadata;
        return this;
    }

    /**
     * 附加属性
     * @return {@code this}.
     */
    public FileDetail setAttr(final String attr) {
        this.attr = attr;
        return this;
    }

    /**
     * 文件ACL
     * @return {@code this}.
     */
    public FileDetail setFileAcl(final String fileAcl) {
        this.fileAcl = fileAcl;
        return this;
    }

    /**
     * 缩略图文件ACL
     * @return {@code this}.
     */
    public FileDetail setThFileAcl(final String thFileAcl) {
        this.thFileAcl = thFileAcl;
        return this;
    }

    /**
     * 哈希信息
     * @return {@code this}.
     */
    public FileDetail setHashInfo(final String hashInfo) {
        this.hashInfo = hashInfo;
        return this;
    }

    /**
     * 上传ID，仅在手动分片上传时使用
     * @return {@code this}.
     */
    public FileDetail setUploadId(final String uploadId) {
        this.uploadId = uploadId;
        return this;
    }

    /**
     * 上传状态，仅在手动分片上传时使用，1：初始化完成，2：上传完成
     * @return {@code this}.
     */
    public FileDetail setUploadStatus(final Integer uploadStatus) {
        this.uploadStatus = uploadStatus;
        return this;
    }

    /**
     * 创建时间
     * @return {@code this}.
     */
    public FileDetail setCreateTime(final LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    @Override
    public String toString() {
        return "FileDetail(id=" + this.getId() + ", url=" + this.getUrl() + ", size=" + this.getSize() + ", filename=" + this.getFilename() + ", originalFilename=" + this.getOriginalFilename() + ", basePath=" + this.getBasePath() + ", path=" + this.getPath() + ", ext=" + this.getExt() + ", contentType=" + this.getContentType() + ", platform=" + this.getPlatform() + ", thUrl=" + this.getThUrl() + ", thFilename=" + this.getThFilename() + ", thSize=" + this.getThSize() + ", thContentType=" + this.getThContentType() + ", objectId=" + this.getObjectId() + ", objectType=" + this.getObjectType() + ", metadata=" + this.getMetadata() + ", userMetadata=" + this.getUserMetadata() + ", thMetadata=" + this.getThMetadata() + ", thUserMetadata=" + this.getThUserMetadata() + ", attr=" + this.getAttr() + ", fileAcl=" + this.getFileAcl() + ", thFileAcl=" + this.getThFileAcl() + ", hashInfo=" + this.getHashInfo() + ", uploadId=" + this.getUploadId() + ", uploadStatus=" + this.getUploadStatus() + ", createTime=" + this.getCreateTime() + ")";
    }
}
