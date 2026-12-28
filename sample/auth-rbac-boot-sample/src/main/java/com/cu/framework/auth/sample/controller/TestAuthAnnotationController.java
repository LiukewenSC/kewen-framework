package com.cu.framework.auth.sample.controller;

import org.slf4j.LoggerFactory;

import org.slf4j.Logger;

import com.cu.framework.auth.core.AuthDataOperation;
import com.cu.framework.auth.core.AuthMenu;
import com.cu.framework.auth.core.AuthMenuDoc;
import com.cu.framework.auth.core.data.edit.DataIdCarrier;
import com.cu.framework.auth.sample.model.TestauthAnnotationBusinessResp;
import com.cu.framework.auth.sample.mp.service.TestauthAnnotationBusinessMpService;
import com.cu.framework.basic.model.PageReq;
import com.cu.framework.basic.model.PageResult;
import com.cu.framework.basic.model.Result;
import com.cu.framework.basic.utils.BeanUtil;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 测试权限数据范围Controller
 * @author kewen
 * @descrpition
 * @since 2023-12-26
 */
@RestController
@RequestMapping("/test")
public class TestAuthAnnotationController {
    private static final Logger log = LoggerFactory.getLogger(TestAuthAnnotationController.class);
    /**
     * 示例数据范围预期可见的业务数据条数
     */
    private static final int EXPECTED_VISIBLE_COUNT = 1;
    private final TestauthAnnotationBusinessMpService testauthAnnotationBusinessMpService;

    /**
     * 测试数据范围。
     * 数据范围声明在 TestauthAnnotationBusinessMpMapper 的查询方法上
     * @return
     */
    @GetMapping("/dataRange")
    public List<TestauthAnnotationBusinessResp> testDataRange() {
        java.util.List<com.cu.framework.auth.sample.mp.entity.TestauthAnnotationBusiness> list = testauthAnnotationBusinessMpService.listAuthRange();
        log.debug("dataRange list size: {}", list.size());
        Assert.isTrue(list.size() == EXPECTED_VISIBLE_COUNT, "菜单列表为空");
        return BeanUtil.toList(list, TestauthAnnotationBusinessResp.class);
    }

    /**
     * 测试数据范围的分页版本，列表与计数各是一条声明过的语句，总数与行集口径一致
     * @return
     */
    @GetMapping("/pageDataRange")
    public Result<PageResult<TestauthAnnotationBusinessResp>> pageDataRange(PageReq pageReq) {
        PageResult<com.cu.framework.auth.sample.mp.entity.TestauthAnnotationBusiness> result = testauthAnnotationBusinessMpService.pageAuthRange(pageReq);
        Assert.isTrue(!result.getData().isEmpty(), "测试的表数据为空");
        PageResult<TestauthAnnotationBusinessResp> resp = PageResult.of(result.getPage(), result.getSize(), result.getTotal(), BeanUtil.toList(result.getData(), TestauthAnnotationBusinessResp.class));
        return Result.success(resp);
    }

    /**
     * 测试数据编辑
     * @return
     */
    @PostMapping("/dataEdit")
    @AuthDataOperation(businessFunction = "testedit")
    public Result<EditDataIdCarrier> testDataEdit(@RequestBody EditDataIdCarrier editBusinessData) {
        log.info("successEdit");
        return Result.success(editBusinessData);
    }

    /**
     * 测试批量数据编辑：一次提交多条业务数据ID，全部命中才放行，任一条无权限即整体拒绝
     * @return
     */
    @PostMapping("/dataEditBatch")
    @AuthDataOperation(businessFunction = "testedit")
    public Result<List<EditDataIdCarrier>> testDataEditBatch(@RequestBody List<EditDataIdCarrier> editBusinessDataList) {
        log.info("successBatchEdit");
        return Result.success(editBusinessDataList);
    }

    /**
     * 测试菜单控制
     * @return
     */
    @AuthMenu
    @AuthMenuDoc(name = "测试菜单控制")
    @GetMapping("/checkMenu")
    public Result<String> testCheckMenu() {
        return Result.success("成功通过注解AuthMenu完成控制");
    }

    /**
     * 测试菜单控制
     * @return
     */
    @AuthMenu
    @AuthMenuDoc(name = "测试菜单控制无权限")
    @GetMapping("/checkMenuNone")
    public String testCheckMenuNone() {
        return "没有权限执行";
    }


    /**
     * 测试数据编辑接口的请求体，实现 DataIdCarrier 交出业务数据 ID，
     * 供 @AuthDataOperation 切面校验当前登录人对该数据的操作权限
     *
     * @param id   业务数据 ID，即数据权限校验时的 dataId
     * @param name 演示字段
     * @author kewen
     * @since 2026-02-12
     */
    public record EditDataIdCarrier(Long id, String name) implements DataIdCarrier<Long> {

        @Override
        public Collection<Long> getDataIds() {
            return Collections.singletonList(id);
        }
    }
    public TestAuthAnnotationController(final TestauthAnnotationBusinessMpService testauthAnnotationBusinessMpService) {
        this.testauthAnnotationBusinessMpService = testauthAnnotationBusinessMpService;
    }
}
