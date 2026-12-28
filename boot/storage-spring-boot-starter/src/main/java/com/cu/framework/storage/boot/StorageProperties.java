package com.cu.framework.storage.boot;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 存储配置
 * @author kewen
 * @since 2023-04-24
 */
@ConfigurationProperties("cu.storage")
public class StorageProperties {
    /**
     * 预留字段，当前实现固定使用七牛；配置本项不会切换存储类型
     */
    private String type;
    /**
     * accessKey
     */
    private String accessKey;
    /**
     * secretKey
     */
    private String secretKey;
    /**
     * 存储捅空间
     */
    private String bucket;
    /**
     * 存储根目录
     */
    private String rootPath = "";
    /**
     * 存储桶是否为公开空间；为 false 时生成的下载链接会带有效期签名
     */
    /**
     * 存储桶是否为公开空间；为 false 时生成的下载链接会带有效期签名。
     * 推荐配置键为 {@code cu.storage.public-space-enabled}，同时通过遗留别名兼容 {@code cu.storage.is-public}。
     */
    private Boolean publicSpaceEnabled = true;

    /**
     * 兼容旧配置键 {@code cu.storage.is-public}
     */
    @Deprecated
    public void setIsPublic(Boolean isPublic) {
        this.publicSpaceEnabled = isPublic;
    }

    /**
     * 兼容旧调用方读取公开空间标记
     */
    @Deprecated
    public Boolean getIsPublic() {
        return publicSpaceEnabled;
    }

    /**
     * 下载域，即下载图片时访问的域名地址
     */
    private String downloadDomain;
    /**
     * 回调地址，上传成功后的回调地址
     */
    private String uploadCallbackUrl;
    /**
     * 存储区域，取值为七牛的区域标识：region0/huadong、region1/huabei、region2/huanan、
     * region3/beimei、region4/xinjiapo、auto。
     * 默认 region2，与改造前在 StorageAutoConfiguration 中硬编码的机房保持一致
     */
    private String region = "region2";
    /**
     * 数据处理（转码等）的异步通知地址；为空时上传凭证中不写入 persistentNotifyUrl 策略。
     * 不提供默认值——该地址属于具体部署环境，框架内置会让所有使用方的回调打到同一个域名
     */
    private String persistentNotifyUrl;
    /**
     * 生成的下载链接是否使用 https。
     * 依赖 downloadDomain 已在存储侧配置好证书，因此默认 false 以保持现有部署的行为不变
     */
    private Boolean useHttpsDownload = false;
    public StorageProperties() {
    }

    /**
     * 预留字段，当前实现固定使用七牛；配置本项不会切换存储类型
     */
    public String getType() {
        return this.type;
    }

    /**
     * accessKey
     */
    public String getAccessKey() {
        return this.accessKey;
    }

    /**
     * secretKey
     */
    public String getSecretKey() {
        return this.secretKey;
    }

    /**
     * 存储捅空间
     */
    public String getBucket() {
        return this.bucket;
    }

    /**
     * 存储根目录
     */
    public String getRootPath() {
        return this.rootPath;
    }

    /**
     * 存储桶是否为公开空间；为 false 时生成的下载链接会带有效期签名。
     * 推荐配置键为 {@code cu.storage.public-space-enabled}，同时通过遗留别名兼容 {@code cu.storage.is-public}。
     */
    public Boolean getPublicSpaceEnabled() {
        return this.publicSpaceEnabled;
    }

    /**
     * 下载域，即下载图片时访问的域名地址
     */
    public String getDownloadDomain() {
        return this.downloadDomain;
    }

    /**
     * 回调地址，上传成功后的回调地址
     */
    public String getUploadCallbackUrl() {
        return this.uploadCallbackUrl;
    }

    /**
     * 存储区域，取值为七牛的区域标识：region0/huadong、region1/huabei、region2/huanan、
     * region3/beimei、region4/xinjiapo、auto。
     * 默认 region2，与改造前在 StorageAutoConfiguration 中硬编码的机房保持一致
     */
    public String getRegion() {
        return this.region;
    }

    /**
     * 数据处理（转码等）的异步通知地址；为空时上传凭证中不写入 persistentNotifyUrl 策略。
     * 不提供默认值——该地址属于具体部署环境，框架内置会让所有使用方的回调打到同一个域名
     */
    public String getPersistentNotifyUrl() {
        return this.persistentNotifyUrl;
    }

    /**
     * 生成的下载链接是否使用 https。
     * 依赖 downloadDomain 已在存储侧配置好证书，因此默认 false 以保持现有部署的行为不变
     */
    public Boolean getUseHttpsDownload() {
        return this.useHttpsDownload;
    }

    /**
     * 预留字段，当前实现固定使用七牛；配置本项不会切换存储类型
     */
    public void setType(final String type) {
        this.type = type;
    }

    /**
     * accessKey
     */
    public void setAccessKey(final String accessKey) {
        this.accessKey = accessKey;
    }

    /**
     * secretKey
     */
    public void setSecretKey(final String secretKey) {
        this.secretKey = secretKey;
    }

    /**
     * 存储捅空间
     */
    public void setBucket(final String bucket) {
        this.bucket = bucket;
    }

    /**
     * 存储根目录
     */
    public void setRootPath(final String rootPath) {
        this.rootPath = rootPath;
    }

    /**
     * 存储桶是否为公开空间；为 false 时生成的下载链接会带有效期签名。
     * 推荐配置键为 {@code cu.storage.public-space-enabled}，同时通过遗留别名兼容 {@code cu.storage.is-public}。
     */
    public void setPublicSpaceEnabled(final Boolean publicSpaceEnabled) {
        this.publicSpaceEnabled = publicSpaceEnabled;
    }

    /**
     * 下载域，即下载图片时访问的域名地址
     */
    public void setDownloadDomain(final String downloadDomain) {
        this.downloadDomain = downloadDomain;
    }

    /**
     * 回调地址，上传成功后的回调地址
     */
    public void setUploadCallbackUrl(final String uploadCallbackUrl) {
        this.uploadCallbackUrl = uploadCallbackUrl;
    }

    /**
     * 存储区域，取值为七牛的区域标识：region0/huadong、region1/huabei、region2/huanan、
     * region3/beimei、region4/xinjiapo、auto。
     * 默认 region2，与改造前在 StorageAutoConfiguration 中硬编码的机房保持一致
     */
    public void setRegion(final String region) {
        this.region = region;
    }

    /**
     * 数据处理（转码等）的异步通知地址；为空时上传凭证中不写入 persistentNotifyUrl 策略。
     * 不提供默认值——该地址属于具体部署环境，框架内置会让所有使用方的回调打到同一个域名
     */
    public void setPersistentNotifyUrl(final String persistentNotifyUrl) {
        this.persistentNotifyUrl = persistentNotifyUrl;
    }

    /**
     * 生成的下载链接是否使用 https。
     * 依赖 downloadDomain 已在存储侧配置好证书，因此默认 false 以保持现有部署的行为不变
     */
    public void setUseHttpsDownload(final Boolean useHttpsDownload) {
        this.useHttpsDownload = useHttpsDownload;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StorageProperties)) return false;
        final StorageProperties other = (StorageProperties) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$publicSpaceEnabled = this.getPublicSpaceEnabled();
        final Object other$publicSpaceEnabled = other.getPublicSpaceEnabled();
        if (this$publicSpaceEnabled == null ? other$publicSpaceEnabled != null : !this$publicSpaceEnabled.equals(other$publicSpaceEnabled)) return false;
        final Object this$useHttpsDownload = this.getUseHttpsDownload();
        final Object other$useHttpsDownload = other.getUseHttpsDownload();
        if (this$useHttpsDownload == null ? other$useHttpsDownload != null : !this$useHttpsDownload.equals(other$useHttpsDownload)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$accessKey = this.getAccessKey();
        final Object other$accessKey = other.getAccessKey();
        if (this$accessKey == null ? other$accessKey != null : !this$accessKey.equals(other$accessKey)) return false;
        final Object this$secretKey = this.getSecretKey();
        final Object other$secretKey = other.getSecretKey();
        if (this$secretKey == null ? other$secretKey != null : !this$secretKey.equals(other$secretKey)) return false;
        final Object this$bucket = this.getBucket();
        final Object other$bucket = other.getBucket();
        if (this$bucket == null ? other$bucket != null : !this$bucket.equals(other$bucket)) return false;
        final Object this$rootPath = this.getRootPath();
        final Object other$rootPath = other.getRootPath();
        if (this$rootPath == null ? other$rootPath != null : !this$rootPath.equals(other$rootPath)) return false;
        final Object this$downloadDomain = this.getDownloadDomain();
        final Object other$downloadDomain = other.getDownloadDomain();
        if (this$downloadDomain == null ? other$downloadDomain != null : !this$downloadDomain.equals(other$downloadDomain)) return false;
        final Object this$uploadCallbackUrl = this.getUploadCallbackUrl();
        final Object other$uploadCallbackUrl = other.getUploadCallbackUrl();
        if (this$uploadCallbackUrl == null ? other$uploadCallbackUrl != null : !this$uploadCallbackUrl.equals(other$uploadCallbackUrl)) return false;
        final Object this$region = this.getRegion();
        final Object other$region = other.getRegion();
        if (this$region == null ? other$region != null : !this$region.equals(other$region)) return false;
        final Object this$persistentNotifyUrl = this.getPersistentNotifyUrl();
        final Object other$persistentNotifyUrl = other.getPersistentNotifyUrl();
        if (this$persistentNotifyUrl == null ? other$persistentNotifyUrl != null : !this$persistentNotifyUrl.equals(other$persistentNotifyUrl)) return false;
        return true;
    }
    protected boolean canEqual(final Object other) {
        return other instanceof StorageProperties;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $publicSpaceEnabled = this.getPublicSpaceEnabled();
        result = result * PRIME + ($publicSpaceEnabled == null ? 43 : $publicSpaceEnabled.hashCode());
        final Object $useHttpsDownload = this.getUseHttpsDownload();
        result = result * PRIME + ($useHttpsDownload == null ? 43 : $useHttpsDownload.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $accessKey = this.getAccessKey();
        result = result * PRIME + ($accessKey == null ? 43 : $accessKey.hashCode());
        final Object $secretKey = this.getSecretKey();
        result = result * PRIME + ($secretKey == null ? 43 : $secretKey.hashCode());
        final Object $bucket = this.getBucket();
        result = result * PRIME + ($bucket == null ? 43 : $bucket.hashCode());
        final Object $rootPath = this.getRootPath();
        result = result * PRIME + ($rootPath == null ? 43 : $rootPath.hashCode());
        final Object $downloadDomain = this.getDownloadDomain();
        result = result * PRIME + ($downloadDomain == null ? 43 : $downloadDomain.hashCode());
        final Object $uploadCallbackUrl = this.getUploadCallbackUrl();
        result = result * PRIME + ($uploadCallbackUrl == null ? 43 : $uploadCallbackUrl.hashCode());
        final Object $region = this.getRegion();
        result = result * PRIME + ($region == null ? 43 : $region.hashCode());
        final Object $persistentNotifyUrl = this.getPersistentNotifyUrl();
        result = result * PRIME + ($persistentNotifyUrl == null ? 43 : $persistentNotifyUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StorageProperties(type=" + this.getType() + ", accessKey=" + this.getAccessKey() + ", secretKey=" + this.getSecretKey() + ", bucket=" + this.getBucket() + ", rootPath=" + this.getRootPath() + ", publicSpaceEnabled=" + this.getPublicSpaceEnabled() + ", downloadDomain=" + this.getDownloadDomain() + ", uploadCallbackUrl=" + this.getUploadCallbackUrl() + ", region=" + this.getRegion() + ", persistentNotifyUrl=" + this.getPersistentNotifyUrl() + ", useHttpsDownload=" + this.getUseHttpsDownload() + ")";
    }
}
