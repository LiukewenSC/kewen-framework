package com.cu.framework.auth.rbac.security;

import com.cu.framework.auth.rbac.model.DictTypeConstant;
import com.cu.framework.authentication.SecurityUserContext;
import com.cu.framework.authentication.model.SecurityUser;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.model.Result;
import com.cu.framework.dict.service.DictPlainValueService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 当前登录用户接口，路径取自 {@code cu.security.current-user-url}（默认 /currentUser）。
 * 未登录时由 SecurityUserContext 抛出 NoLoginException，交给安全异常 advice 返回 401。
 *
 * @author kewen
 * @since 2026-10-27
 */
@RestController
public class RbacCurrentUserEndpoint {

    private final DictPlainValueService dictPlainValueService;

    public RbacCurrentUserEndpoint(final DictPlainValueService dictPlainValueService) {
        this.dictPlainValueService = dictPlainValueService;
    }

    /**
     * 返回当前登录用户的身份信息，不包含密码
     *
     * @return 当前用户信息
     */
    @GetMapping("${cu.security.current-user-url:/currentUser}")
    public Result<RbacCurrentUserResp> currentUser() {
        return Result.success(RbacCurrentUserResp.of(SecurityUserContext.getCurrentUser()));
    }

    /**
     * 读取当前登录用户本人请求的 USER 字典有效值。
     * 流程：获取登录态用户 ID → 解析并去重逗号分隔的字典编码 → 空编码直接返回空映射
     * → 调用受信任明文值服务读取本人 USER 值（不应用展示脱敏）→ 空结果兜底为空映射。
     * 该端点是 USER 字典明文唯一出口；不接受客户端传入用户/目标标识。
     *
     * @param codes 逗号分隔的字典编码列表
     * @return code -> 有效字符串值；缺省、空白或未命中的编码不出现
     */
    @GetMapping("${cu.security.current-user-url:/currentUser}/dicts")
    public Result<Map<String, String>> currentUserDicts(
        @RequestParam(value = "codes", required = false) String codes) {
        // 1. 目标固定为当前登录用户本人，未登录时由 SecurityUserContext 抛 NoLoginException
        SecurityUser currentUser = SecurityUserContext.getCurrentUser();
        Long userId = currentUser.getId();
        if (userId == null) {
            throw new BizException("当前用户ID缺失");
        }
        // 2. 解析编码列表：去空白、去空项、保序去重
        List<String> requestedCodes = parseCodes(codes);
        if (requestedCodes.isEmpty()) {
            // 3. 空编码请求不查询字典定义或值，直接返回空映射
            return Result.success(Collections.emptyMap());
        }
        // 4. 走受信任明文值服务：即使定义开启展示加密也返回明文，供本人查看自己的信息
        Map<String, String> values =
            dictPlainValueService.mapPlainValuesByTarget(DictTypeConstant.USER, userId, requestedCodes);
        return Result.success(values == null ? Collections.emptyMap() : values);
    }

    /**
     * 解析逗号分隔的字典编码：忽略空白项，按首次出现顺序去重
     */
    private static List<String> parseCodes(String codes) {
        if (codes == null || codes.trim().isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> distinct = new LinkedHashSet<>();
        for (String raw : codes.split(",")) {
            if (raw == null) {
                continue;
            }
            String code = raw.trim();
            if (!code.isEmpty()) {
                distinct.add(code);
            }
        }
        return distinct.isEmpty() ? Collections.emptyList() : new ArrayList<>(distinct);
    }
}
