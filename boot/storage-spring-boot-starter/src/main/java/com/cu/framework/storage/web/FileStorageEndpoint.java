package com.cu.framework.storage.web;

import org.slf4j.LoggerFactory;

import org.slf4j.Logger;

import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.model.Result;
import com.cu.framework.storage.core.model.FileInfo;
import com.cu.framework.storage.web.model.FileInfoResp;
import com.cu.framework.storage.web.model.PreUploadTokenReq;
import com.cu.framework.storage.web.model.PreUploadTokenResp;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * @author kewen
 * @since 2023-04-24
 */
@RestController
@RequestMapping("/storage")
public class FileStorageEndpoint {
    private static final Logger log = LoggerFactory.getLogger(FileStorageEndpoint.class);
    private final FileStorageProcessor fileStorageProcessor;

    /**
     * 客户端上传模式  生成token
     * @param req
     * @return
     */
    @PostMapping("/genUploadToken")
    public Result<PreUploadTokenResp> getUploadToken(@RequestBody @Validated PreUploadTokenReq req) {
        log.info("上传文件获取token fileName={}", req.fileName());
        String yyyyMMdd = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        PreUploadTokenResp resp = fileStorageProcessor.genUploadToken(yyyyMMdd, req.fileName());
        return Result.success(resp);
    }

    /**
     * 服务端上传
     * @param relativeDirectory
     * @param file
     * @return
     */
    @PostMapping("/upload")
    public Result<FileInfoResp> upload(@RequestParam("relativeDirectory") String relativeDirectory, MultipartFile file) {
        try {
            //原始文件名
            String originalFilename = file.getOriginalFilename();
            // 文件类型 如文本(text/plain), 图片(image/png)
            String contentType = file.getContentType();
            InputStream inputStream = file.getInputStream();
            FileInfo fileInfo = fileStorageProcessor.upload(relativeDirectory, originalFilename, contentType, inputStream);
            return Result.success(FileInfoResp.from(fileInfo));
        } catch (IOException e) {
            throw new BizException(e);
        }
    }

    /**
     * 获取单个文件的下载信息（GET /storage/getDownloadUrl）
     * @param fileId 文件 ID
     * @return 包含文件下载链接等信息的成功结果
     */
    @GetMapping("/getDownloadUrl")
    public Result<FileInfoResp> getDownloadUrl(@RequestParam("fileId") Long fileId) {
        FileInfo result = fileStorageProcessor.getDownloadInfo(fileId);
        return Result.success(FileInfoResp.from(result));
    }

    /**
     * 批量获取文件的下载信息（GET /storage/listDownloadUrl）
     * @param fileIds 文件 ID 列表
     * @return 包含各文件下载链接等信息的成功结果
     */
    @GetMapping("/listDownloadUrl")
    public Result<List<FileInfoResp>> listDownloadUrl(List<Long> fileIds) {
        List<FileInfo> result = fileStorageProcessor.listDownloadInfo(fileIds);
        List<FileInfoResp> resps = result.stream().map(FileInfoResp::from).toList();
        return Result.success(resps);
    }
    public FileStorageEndpoint(final FileStorageProcessor fileStorageProcessor) {
        this.fileStorageProcessor = fileStorageProcessor;
    }
}
