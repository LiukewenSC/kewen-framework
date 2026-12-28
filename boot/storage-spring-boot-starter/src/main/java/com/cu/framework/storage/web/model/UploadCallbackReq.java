package com.cu.framework.storage.web.model;

/**
 * 上传回调请求
 *
 * @param fileId   文件记录 ID，对应回调 body 中的 x:fileId 自定义变量
 * @param key      文件在存储中的 key
 * @param hash     文件哈希（七牛 etag）
 * @param bucket   存储桶名称
 * @param size     文件大小（字节，七牛 fsize）
 * @param mimeType 文件 MIME 类型
 * @author kewen
 * @since 2023-06-19
 */
public record UploadCallbackReq(
        Long fileId,
        String key,
        String hash,
        String bucket,
        Long size,
        String mimeType) {
}
