package com.cu.framework.storage.web.model;

import com.cu.framework.storage.core.model.FileInfo;
import lombok.Data;

/**
 * 文件信息响应模型
 *
 * @author kewen
 * @since 2026-12-26
 */
@Data
public class FileInfoResp {

    /** 文件 ID */
    private Long fileId;

    /** 文件名 */
    private String fileName;

    /** 文件访问链接 */
    private String url;

    /** 文件大小（字节） */
    private Long size;

    public static FileInfoResp from(FileInfo fileInfo) {
        if (fileInfo == null) {
            return null;
        }
        FileInfoResp resp = new FileInfoResp();
        resp.setFileId(fileInfo.getFileId());
        resp.setFileName(fileInfo.getFileName());
        resp.setUrl(fileInfo.getUrl());
        resp.setSize(fileInfo.getSize());
        return resp;
    }
}
