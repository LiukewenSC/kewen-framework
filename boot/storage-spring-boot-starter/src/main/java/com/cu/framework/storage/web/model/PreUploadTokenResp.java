package com.cu.framework.storage.web.model;

/**
 * 预上传凭证
 *
 * @param fileId      预保存的文件记录 ID（sys_storage_file 表主键）
 * @param key         文件在存储中的完整 key
 * @param uploadToken 上传凭证，客户端凭此直传存储
 * @author kewen
 * @since 2023-06-19
 */
public record PreUploadTokenResp(Long fileId, String key, String uploadToken) {
}
