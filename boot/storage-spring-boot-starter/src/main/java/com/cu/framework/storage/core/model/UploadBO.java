package com.cu.framework.storage.core.model;

/**
 * 文件上传返回结果
 *
 * @param key  上传后文件在存储中的 key
 * @param hash 文件哈希（七牛 etag）
 * @param size 文件大小（字节）
 * @author kewen
 * @since 2023-04-24
 */
public record UploadBO(String key, String hash, Long size) {
}
