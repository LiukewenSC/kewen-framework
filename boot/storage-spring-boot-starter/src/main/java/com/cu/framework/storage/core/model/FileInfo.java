package com.cu.framework.storage.core.model;

/**
 * 文件信息
 *
 * @param fileId   文件 ID
 * @param fileName 文件名
 * @param url      文件访问链接
 * @param size     文件大小（字节）
 * @author kewen
 * @since 2023-04-24
 */
public record FileInfo(Long fileId, String fileName, String url, Long size) {
}
