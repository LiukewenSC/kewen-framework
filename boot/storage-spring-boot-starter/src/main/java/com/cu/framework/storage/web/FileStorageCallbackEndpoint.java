package com.cu.framework.storage.web;

import org.slf4j.LoggerFactory;

import org.slf4j.Logger;

import com.cu.framework.basic.model.Result;
import com.cu.framework.storage.core.model.FileInfo;
import com.cu.framework.storage.web.model.FileInfoResp;
import com.cu.framework.storage.web.model.UploadCallbackReq;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

/**
 * 文件上传完成回调
 *
 * @author kewen
 * @since 2023-06-19
 */
@RestController
@RequestMapping("/storage")
public class FileStorageCallbackEndpoint {
    private static final Logger log = LoggerFactory.getLogger(FileStorageCallbackEndpoint.class);
    private final FileStorageProcessor fileStorageProcessor;

    /**
     * 文件上传回调函数
     *
     * @param req
     * @return
     */
    @PostMapping("/upload/callback")
    public Result<UploadCallbackReq> uploadCallback(@RequestBody UploadCallbackReq req) {
        log.info("上传文件回调 req: fileId={}, key={}", req.fileId(), req.key());
        fileStorageProcessor.uploadCallback(req);
        return Result.success(req);
    }

    /**
     * 根据文件 ID 查询文件下载信息（GET /storage/getFileById）
     * @param id 文件 ID
     * @return 包含文件下载信息的成功结果
     */
    @GetMapping("/getFileById")
    public Result<FileInfoResp> getFileById(@RequestParam Long id) {
        FileInfo downloadInfo = fileStorageProcessor.getDownloadInfo(id);
        return Result.success(FileInfoResp.from(downloadInfo));
    }

    /**
     * 文件上传回调函数
     *
     * @param req
     * @return
     */
    @PostMapping("/upload/callbackAsync")
    public Result<Void> uploadCallbackAsync(@RequestBody Map<String, Object> req) {
        log.info("上传文件回调异步 req keys: {}", req.keySet());
        //fileStorageProcessor.uploadCallback(req);
        return Result.success();
    }
    public FileStorageCallbackEndpoint(final FileStorageProcessor fileStorageProcessor) {
        this.fileStorageProcessor = fileStorageProcessor;
    }
}
