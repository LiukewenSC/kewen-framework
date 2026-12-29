package com.cu.framework.auth.rbac.model;

import com.cu.framework.auth.rbac.model.req.UserAddReq;
import com.cu.framework.auth.rbac.model.resp.UserBasicResp;
import com.cu.framework.auth.rbac.model.resp.UserResp;
import com.cu.framework.auth.rbac.mp.entity.SysUser;
import com.cu.framework.basic.utils.BeanUtil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/**
 * 纯数据模型迁移 record 后的转换与校验元数据契约
 */
public class RecordModelContractTest {

    @Test
    public void recordRequestConvertsToEntityAndRecordResponseConvertsFromEntity() {
        UserAddReq req = new UserAddReq("张三", "昵称", "zhangsan", "13800138000",
                "zhangsan@example.com", 9L, 1, 2L, Arrays.asList(3L, 4L),
                java.util.Collections.singletonMap("employee_no", "A001"));

        SysUser user = BeanUtil.toBean(req, SysUser.class);
        Assert.assertEquals("张三", user.getName());
        Assert.assertEquals("zhangsan", user.getUsername());
        Assert.assertEquals(Integer.valueOf(1), user.getGender());

        SysUser source = new SysUser().setId(7L).setName("李四").setUsername("lisi");
        UserBasicResp basic = BeanUtil.toBean(source, UserBasicResp.class);
        Assert.assertEquals(Long.valueOf(7L), basic.id());
        Assert.assertEquals("李四", basic.name());
        Assert.assertEquals("lisi", basic.username());

        List<UserResp> resps = BeanUtil.toList(Arrays.asList(source), UserResp.class);
        Assert.assertEquals(1, resps.size());
        Assert.assertEquals(Long.valueOf(7L), resps.get(0).id());
        Assert.assertEquals("李四", resps.get(0).name());
    }

    @Test
    public void recordComponentConstraintsKeepMessages() throws Exception {
        Assert.assertTrue(UserAddReq.class.isRecord());
        NotBlank username = UserAddReq.class.getDeclaredField("username").getAnnotation(NotBlank.class);
        Assert.assertNotNull(username);
        Assert.assertEquals("用户名不能为空", username.message());

        NotNull primaryDeptId = UserAddReq.class.getDeclaredField("primaryDeptId").getAnnotation(NotNull.class);
        Assert.assertNotNull(primaryDeptId);
        Assert.assertEquals("主要部门不能为空", primaryDeptId.message());
    }
}
