package com.cu.framework.storage.core.model;

/**
 * 预上传凭证
 *
 * @param key         文件在存储中的完整 key（根目录/相对目录/文件名）
 * @param uploadToken 上传凭证，客户端凭此直传存储
 * @author kewen
 * @since 2023-06-19
 */
public record PreUploadTokenBO(String key, String uploadToken) {
}
