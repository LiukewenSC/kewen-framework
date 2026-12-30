package com.cu.framework.auth.rbac.extension;

import com.cu.framework.dict.service.impl.DictDefineServiceImpl;
import com.cu.framework.dict.service.impl.DictValueServiceImpl;

import com.cu.framework.auth.rbac.controller.RbacDictController;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.model.IdReq;
import com.cu.framework.basic.model.Result;
import com.cu.framework.dict.strategy.value.DefaultDictValueStrategy;
import com.cu.framework.dict.service.DictDefineService;
import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.service.DictTypeService;
import com.cu.framework.dict.service.DictValueService;
import com.cu.framework.dict.model.req.DictDefineAddReq;
import com.cu.framework.dict.mp.entity.SysDictDefine;
import com.cu.framework.dict.mp.entity.SysDictValue;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * RBAC 管理端点对通用字典能力的集成测试：开放类型、唯一约束与删除级联
 *
 * @author kewen
 * @since 2026-12-30
 */
public class RbacDictIntegrationTest {

    @BeforeClass
    public static void initTableInfo() {
        DictTestSupport.initTableInfo();
    }

    @Test
    public void rbacControllerUsesGenericServiceForOpenTypeDuplicateAndDeleteCascade() {
        List<SysDictDefine> defines = new ArrayList<>();
        List<SysDictValue> rows = new ArrayList<>();
        DefaultDictValueStrategy defaultStrategy =
                new DefaultDictValueStrategy(DictTestSupport.valueService(rows));
        DictMaskService maskService = DictTestSupport.maskService();
        DictTypeService typeService = DictTestSupport.typeService(maskService);
        DictValueService dictValueService = new DictValueServiceImpl(
                DictTestSupport.defineService(defines), defaultStrategy,
                Collections.singletonList(defaultStrategy), null, typeService);
        DictDefineService dictDefineService = new DictDefineServiceImpl(
                DictTestSupport.defineService(defines), dictValueService, null, maskService, typeService);
        RbacDictController controller = new RbacDictController(dictDefineService);

        Result<Boolean> added = controller.add(new DictDefineAddReq(
                "ORDER", "channel", "订单渠道", "TEXT", 32, null, null, false, null, null, null, null));
        Assert.assertEquals(Boolean.TRUE, added.getData());
        Assert.assertEquals(1, defines.size());
        Assert.assertEquals("ORDER", defines.get(0).getType());

        try {
            controller.add(new DictDefineAddReq(
                    "ORDER", "channel", "重复渠道", "TEXT", 32, null, null, false, null, null, null, null));
            Assert.fail("重复 (type, code) 应被拒绝");
        } catch (BizException ex) {
            Assert.assertTrue(ex.getMessage().contains("字典编码已存在"));
        }
        Assert.assertEquals(1, defines.size());

        dictValueService.replaceValues("ORDER", 100L, Map.of("channel", "ONLINE"));
        Assert.assertEquals(1, rows.size());
        Assert.assertEquals("ONLINE", dictValueService.mapValuesByTarget("ORDER", 100L,
                Collections.singletonList("channel")).get("channel"));

        IdReq deleteReq = new IdReq();
        deleteReq.setId(defines.get(0).getId());
        Result<Boolean> deleted = controller.delete(deleteReq);
        Assert.assertEquals(Boolean.TRUE, deleted.getData());
        Assert.assertTrue("删除定义应清理其值", defines.isEmpty() && rows.isEmpty());
    }
}
