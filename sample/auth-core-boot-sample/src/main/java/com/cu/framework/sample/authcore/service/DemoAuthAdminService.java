package com.cu.framework.sample.authcore.service;

import com.cu.framework.auth.core.AuthDataAdaptor;
import com.cu.framework.auth.core.entity.FlatteningAuthority;
import com.cu.framework.sample.authcore.authobject.DemoAuthObject;
import com.cu.framework.sample.authcore.authobject.RawAuthObject;
import com.cu.framework.sample.authcore.entity.AuthDataRow;
import com.cu.framework.sample.authcore.mapper.AuthDataViewMapper;
import com.cu.framework.sample.authcore.mapper.ExecutionLogMapper;
import com.cu.framework.sample.authcore.model.AuthDataRowResp;
import com.cu.framework.sample.authcore.model.DemoRequests.GrantReq;
import com.cu.framework.sample.authcore.model.DemoRequests.RemoveReq;
import com.cu.framework.basic.utils.BeanUtil;
import org.springframework.stereotype.Service;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 不经注解、直接在 Service 层调用 {@link AuthDataAdaptor} 维护数据权限。
 * <p>
 * 这三个方法构成了行级判定的闭环：授权后同一个调用从拒绝变放行，清空后又回到拒绝，
 * 填充则把某个槽位上已配置的权限读回来。演示用探针模块 probe，不碰真实业务数据
 *
 * @author kewen
 * @since 2026-10-20
 */
@Service
public class DemoAuthAdminService {
    private final AuthDataAdaptor authDataAdaptor;
    private final AuthDataViewMapper authDataViewMapper;
    private final ExecutionLogMapper executionLogMapper;

    /**
     * 把目标数据在指定槽位上的权限整槽设为给定的那一条。
     * <p>
     * 框架按 diff 落库：给定的没有、库里有的会被删掉，库里没有的会被插入。
     * 权限串与描述都原样作为数据绑定，含引号也不会改变语句本身
     *
     * @param req 授权请求
     * @return 写入后该槽位的实际内容
     */
    public Map<String, Object> grant(GrantReq req) {
        RawAuthObject target = new RawAuthObject(Collections.singletonList(new FlatteningAuthority(req.authStr(), req.authDesc())));
        authDataAdaptor.editDataAuths(req.bizModule(), req.bizDataId(), req.action(), target);
        executionLogMapper.insert("authData.grant", String.valueOf(req.bizDataId()), req.bizModule());
        return slotView(req.bizModule(), req.action(), req.bizDataId());
    }

    /**
     * 清空该条数据在所有槽位上的权限——业务里删除这条数据时要做的事
     *
     * @param req 清空请求
     * @return 清空后该业务功能下的剩余行数
     */
    public Map<String, Object> remove(RemoveReq req) {
        authDataAdaptor.deleteBusinessFunctionAuthByDataId(req.bizModule(), req.bizDataId());
        executionLogMapper.insert("authData.remove", String.valueOf(req.bizDataId()), req.bizModule());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("module", req.bizModule());
        result.put("dataId", req.bizDataId());
        result.put("remainingRowsOfModule", authDataViewMapper.listByModule(req.bizModule()).size());
        return result;
    }

    /**
     * 把某个槽位上已配置的权限读进一个权限集合体
     *
     * @param bizModule 业务功能
     * @param action    操作类型
     * @param bizDataId 业务数据ID
     * @return 槽位视图，含读回的权限串
     */
    public Map<String, Object> fill(String bizModule, String action, Long bizDataId) {
        DemoAuthObject authObject = new DemoAuthObject();
        authDataAdaptor.fillDataAuths(bizModule, bizDataId, action, authObject);
        Map<String, Object> result = slotView(bizModule, action, bizDataId);
        Collection<FlatteningAuthority> filled = authObject.listBaseAuth();
        result.put("filledIntoAuthObject", filled);
        return result;
    }

    /**
     * 读回某个槽位的内容，供调用后立即核对
     *
     * @param bizModule 业务功能
     * @param action    操作类型
     * @param bizDataId 业务数据ID
     * @return 槽位视图
     */
    public Map<String, Object> slotView(String bizModule, String action, Long bizDataId) {
        List<AuthDataRow> rows = authDataViewMapper.listSlot(bizModule, action, bizDataId);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("module", bizModule);
        result.put("action", action);
        result.put("dataId", bizDataId);
        result.put("rows", BeanUtil.toList(rows, AuthDataRowResp.class));
        result.put("rowCount", rows.size());
        return result;
    }
    public DemoAuthAdminService(final AuthDataAdaptor authDataAdaptor, final AuthDataViewMapper authDataViewMapper, final ExecutionLogMapper executionLogMapper) {
        this.authDataAdaptor = authDataAdaptor;
        this.authDataViewMapper = authDataViewMapper;
        this.executionLogMapper = executionLogMapper;
    }
}
