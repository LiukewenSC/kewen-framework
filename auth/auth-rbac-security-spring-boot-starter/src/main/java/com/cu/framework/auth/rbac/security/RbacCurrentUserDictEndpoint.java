package com.cu.framework.auth.rbac.security;

import com.cu.framework.auth.rbac.extension.DictValueService;
import com.cu.framework.auth.rbac.model.DictTypeConstant;
import com.cu.framework.authentication.SecurityUserContext;
import com.cu.framework.authentication.model.SecurityUser;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.model.Result;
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
 * 当前登录用户读取本人指定 USER 字典值的受限端点，路径取
 * {@code cu.security.current-user-url}（默认 /currentUser）下的 /dicts。
 * 只要求已登录，不接受客户端传入的目标用户标识，不挂 @AuthMenu。
 * 未登录时由 SecurityUserContext 抛出 NoLoginException，交给安全异常 advice 返回 401。
 *
 * @author kewen
 * @since 2026-12-30
 */
@RestController
public class RbacCurrentUserDictEndpoint {

    private final DictValueService dictValueService;

    public RbacCurrentUserDictEndpoint(final DictValueService dictValueService) {
        this.dictValueService = dictValueService;
    }

    /**
     * 读取当前登录用户本人请求的 USER 字典有效值。
     *
     * @param codes 逗号分隔的字典编码列表
     * @return code -> 有效字符串值；缺省、空白或未命中的编码不出现
     */
    @GetMapping("${cu.security.current-user-url:/currentUser}/dicts")
    public Result<Map<String, String>> currentUserDicts(
            @RequestParam(value = "codes", required = false) String codes) {
        SecurityUser currentUser = SecurityUserContext.getCurrentUser();
        Long userId = currentUser.getId();
        if (userId == null) {
            throw new BizException("当前用户ID缺失");
        }
        List<String> requestedCodes = parseCodes(codes);
        if (requestedCodes.isEmpty()) {
            return Result.success(Collections.emptyMap());
        }
        Map<String, String> values =
                dictValueService.mapValuesByTarget(DictTypeConstant.USER, userId, requestedCodes);
        return Result.success(values == null ? Collections.emptyMap() : values);
    }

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
