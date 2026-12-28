package com.cu.framework.storage.web.model;

import com.cu.framework.storage.core.model.FileInfo;

/**
 * 文件信息响应模型
 *
 * @param fileId   文件 ID
 * @param fileName 文件名
 * @param url      文件访问链接
 * @param size     文件大小（字节）
 * @author kewen
 * @since 2026-12-26
 */
public record FileInfoResp(Long fileId, String fileName, String url, Long size) {

    public static FileInfoResp from(FileInfo fileInfo) {
        if (fileInfo == null) {
            return null;
        }
        return new FileInfoResp(fileInfo.fileId(), fileInfo.fileName(), fileInfo.url(), fileInfo.size());
    }
}
