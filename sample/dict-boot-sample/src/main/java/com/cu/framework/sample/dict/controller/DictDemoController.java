package com.cu.framework.sample.dict.controller;

import com.cu.framework.basic.model.IdReq;
import com.cu.framework.basic.model.Result;
import com.cu.framework.dict.service.DictDefineService;
import com.cu.framework.dict.service.DictValueService;
import com.cu.framework.dict.model.req.DictDefineAddReq;
import com.cu.framework.dict.model.resp.DictDefineResp;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 宿主自有演示接口：dict-spring-boot-starter 本身不注册任何管理 Controller，
 * 本示例显式暴露一组接口演示如何调用字典定义与值服务。
 *
 * @author kewen
 * @since 2026-12-30
 */
@RestController
@RequestMapping("/dict-demo")
public class DictDemoController {

    private final DictDefineService dictDefineService;
    private final DictValueService dictValueService;

    public DictDemoController(DictDefineService dictDefineService, DictValueService dictValueService) {
        this.dictDefineService = dictDefineService;
        this.dictValueService = dictValueService;
    }

    @GetMapping("/definitions")
    public Result<List<DictDefineResp>> definitions(@RequestParam(value = "type", required = false) String type) {
        return Result.success(dictDefineService.list(type));
    }

    @PostMapping("/definitions")
    public Result<Boolean> addDefinition(@RequestBody @Validated DictDefineAddReq req) {
        return Result.success(dictDefineService.add(req));
    }

    @PostMapping("/definitions/delete")
    public Result<Boolean> deleteDefinition(@RequestBody @Validated IdReq req) {
        return Result.success(dictDefineService.delete(req.getId()));
    }

    @PostMapping("/values/{type}/{targetId}")
    public Result<Boolean> replaceValues(@PathVariable String type,
                                         @PathVariable Long targetId,
                                         @RequestBody Map<String, String> dicts) {
        dictValueService.replaceValues(type, targetId, dicts);
        return Result.success(true);
    }

    @GetMapping("/values/{type}/{targetId}")
    public Result<Map<String, String>> values(@PathVariable String type,
                                              @PathVariable Long targetId,
                                              @RequestParam(value = "codes", required = false)
                                              List<String> codes) {
        return Result.success(dictValueService.mapValuesByTarget(type, targetId, codes));
    }
}
