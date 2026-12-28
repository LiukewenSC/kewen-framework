package com.cu.framework.storage.web.model;

import jakarta.validation.constraints.NotBlank;

/**
 * 预上传文件名
 *
 * @param fileName 文件名
 * @author kewen
 * @since 2023-06-21
 */
public record PreUploadTokenReq(@NotBlank(message = "文件名不能为空") String fileName) {
}
