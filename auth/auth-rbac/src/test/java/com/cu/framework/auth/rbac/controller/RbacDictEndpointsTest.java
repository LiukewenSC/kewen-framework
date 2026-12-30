package com.cu.framework.auth.rbac.controller;

import com.cu.framework.dict.service.impl.DictDefineServiceImpl;
import com.cu.framework.dict.service.impl.DictValueServiceImpl;
import com.cu.framework.dict.service.impl.DictTypeServiceImpl;
import com.cu.framework.dict.service.impl.DictMaskServiceImpl;

import com.cu.framework.auth.core.AuthMenu;
import com.cu.framework.auth.core.AuthMenuDoc;
import com.cu.framework.auth.core.menu.MenuApiEntity;
import com.cu.framework.auth.core.menu.MenuApiGeneratorProcessor;
import com.cu.framework.dict.strategy.mask.CustomMaskStrategy;
import com.cu.framework.dict.strategy.value.DefaultDictValueStrategy;
import com.cu.framework.auth.rbac.dict.DeptDictTypeStrategy;
import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.service.DictTypeService;
import com.cu.framework.dict.service.DictValueService;
import com.cu.framework.dict.strategy.mask.EmailMaskStrategy;
import com.cu.framework.dict.strategy.mask.IdCardMaskStrategy;
import com.cu.framework.dict.strategy.mask.NameMaskStrategy;
import com.cu.framework.dict.strategy.mask.PhoneMaskStrategy;
import com.cu.framework.dict.service.DictDefineService;
import com.cu.framework.auth.rbac.extension.RbacMenuApiService;
import com.cu.framework.auth.rbac.dict.RoleDictTypeStrategy;
import com.cu.framework.auth.rbac.dict.UserDictTypeStrategy;
import com.cu.framework.dict.model.DictMaskConfig;
import com.cu.framework.auth.rbac.model.MenuTypeConstant;
import com.cu.framework.dict.model.req.DictDefineAddReq;
import com.cu.framework.dict.model.req.DictDefineUpdateReq;
import com.cu.framework.dict.model.resp.DictDefineResp;
import com.cu.framework.dict.mp.entity.SysDictDefine;
import com.cu.framework.dict.mp.service.SysDictDefineMpService;
import com.cu.framework.dict.mp.service.SysDictValueMpService;
import com.cu.framework.basic.exception.BizException;
import com.cu.framework.basic.model.Result;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import tools.jackson.databind.ObjectMapper;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 数据字典定义管理端点约束测试：固定字面量路径、CRUD 完整、@AuthMenu 登记与继承父权限
 *
 * @author kewen
 * @since 2026-12-29
 */
public class RbacDictEndpointsTest {

    private static final Pattern FIXED_PATH = Pattern.compile("^[A-Z]+ /[a-zA-Z0-9_./-]+$");

    private static Map<String, Method> endpointMethods(Class<?> controllerClass) {
        RequestMapping classMapping = controllerClass.getAnnotation(RequestMapping.class);
        Assert.assertNotNull("控制器应声明类级 RequestMapping", classMapping);
        String prefix = classMapping.value().length > 0 ? classMapping.value()[0] : "";
        Map<String, Method> result = new LinkedHashMap<>();
        for (Method method : controllerClass.getDeclaredMethods()) {
            GetMapping get = method.getAnnotation(GetMapping.class);
            PostMapping post = method.getAnnotation(PostMapping.class);
            if (get == null && post == null) {
                continue;
            }
            String httpMethod = get != null ? "GET" : "POST";
            String[] paths = get != null ? get.value() : post.value();
            for (String path : paths) {
                result.put(httpMethod + " " + prefix + path, method);
            }
        }
        return result;
    }

    @Test
    public void dictEndpointsUseFixedPathsAndProvideDefinitionCrud() {
        Map<String, Method> endpoints = endpointMethods(RbacDictController.class);
        Assert.assertTrue(endpoints.containsKey("GET /rbac/dict/list"));
        Assert.assertTrue(endpoints.containsKey("GET /rbac/dict/page"));
        Assert.assertTrue(endpoints.containsKey("POST /rbac/dict/add"));
        Assert.assertTrue(endpoints.containsKey("POST /rbac/dict/update"));
        Assert.assertTrue(endpoints.containsKey("POST /rbac/dict/delete"));
        for (String endpoint : endpoints.keySet()) {
            Assert.assertTrue("接口路径不得包含路径变量或占位符: " + endpoint,
                    FIXED_PATH.matcher(endpoint).matches());
        }
    }

    @Test
    public void dictControllerAndEndpointsAreGovernedByAuthMenu() {
        AuthMenu classMenu = RbacDictController.class.getAnnotation(AuthMenu.class);
        AuthMenuDoc classDoc = RbacDictController.class.getAnnotation(AuthMenuDoc.class);
        Assert.assertNotNull("字典控制器应声明类级 @AuthMenu", classMenu);
        Assert.assertNotNull("字典控制器应声明类级 @AuthMenuDoc", classDoc);
        Assert.assertEquals("数据字典", classDoc.name());
        for (Method method : endpointMethods(RbacDictController.class).values()) {
            Assert.assertNotNull("字典端点应声明 @AuthMenu: " + method.getName(),
                    method.getAnnotation(AuthMenu.class));
            Assert.assertNotNull("字典端点应声明 @AuthMenuDoc: " + method.getName(),
                    method.getAnnotation(AuthMenuDoc.class));
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, MenuApiEntity> generateMenuRows(HandlerMethod handlerMethod, String pattern) {
        MenuApiGeneratorProcessor processor = new MenuApiGeneratorProcessor();
        Map<RequestMappingInfo, HandlerMethod> handlerMethods = new LinkedHashMap<>();
        handlerMethods.put(RequestMappingInfo.paths(pattern).build(), handlerMethod);
        Field handlerMethodsField = ReflectionUtils.findField(MenuApiGeneratorProcessor.class, "handlerMethods");
        ReflectionUtils.makeAccessible(handlerMethodsField);
        ReflectionUtils.setField(handlerMethodsField, processor, handlerMethods);
        Method process = ReflectionUtils.findMethod(MenuApiGeneratorProcessor.class, "process");
        ReflectionUtils.makeAccessible(process);
        ReflectionUtils.invokeMethod(process, processor);
        Field menuApiMap = ReflectionUtils.findField(MenuApiGeneratorProcessor.class, "menuApiMap");
        ReflectionUtils.makeAccessible(menuApiMap);
        return (Map<String, MenuApiEntity>) ReflectionUtils.getField(menuApiMap, processor);
    }

    @Test
    public void dictModelsExposeRenamedStorageFlagAndDisplayMaskConfig() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        DictDefineAddReq addReq = mapper.readValue(
                "{\"type\":\"USER\",\"code\":\"phone\",\"name\":\"手机号\",\"valueType\":\"TEXT\","
                        + "\"maxLength\":20,\"storageEncrypted\":false,\"displayEncrypted\":true,"
                        + "\"maskConfig\":{\"type\":\"PHONE\"}}",
                DictDefineAddReq.class);
        Assert.assertEquals(Boolean.FALSE, addReq.storageEncrypted());
        Assert.assertEquals(Boolean.TRUE, addReq.displayEncrypted());
        Assert.assertEquals(new DictMaskConfig("PHONE", null, null), addReq.maskConfig());

        DictDefineUpdateReq updateReq = mapper.readValue(
                "{\"id\":1,\"displayEncrypted\":true,\"maskConfig\":{\"type\":\"CUSTOM\",\"prefix\":2,\"suffix\":1}}",
                DictDefineUpdateReq.class);
        Assert.assertEquals(Boolean.TRUE, updateReq.displayEncrypted());
        Assert.assertEquals(new DictMaskConfig("CUSTOM", 2, 1), updateReq.maskConfig());

        DictDefineResp resp = new DictDefineResp(1L, "USER", "phone", "手机号", "TEXT", 20, null, null,
                false, true, new DictMaskConfig("PHONE", null, null), "13800138000", null,
                LocalDateTime.now(), null);
        String respJson = mapper.writeValueAsString(resp);
        Assert.assertTrue(respJson.contains("\"storageEncrypted\":false"));
        Assert.assertTrue(respJson.contains("\"displayEncrypted\":true"));
        Assert.assertTrue(respJson.contains("\"maskConfig\":{\"type\":\"PHONE\""));
        Assert.assertFalse("旧 encrypted 字段不应再出现", respJson.contains("\"encrypted\""));

        List<String> updateFields = new ArrayList<>();
        for (java.lang.reflect.RecordComponent component : DictDefineUpdateReq.class.getRecordComponents()) {
            updateFields.add(component.getName());
        }
        Assert.assertTrue(updateFields.contains("displayEncrypted"));
        Assert.assertTrue(updateFields.contains("maskConfig"));
        Assert.assertFalse("修改模型不允许提交 storageEncrypted", updateFields.contains("storageEncrypted"));
        Assert.assertFalse("修改模型不允许提交 type", updateFields.contains("type"));
        Assert.assertFalse("修改模型不允许提交 code", updateFields.contains("code"));
    }

    @Test
    public void dictAddEndpointPersistsDisplayMaskConfigAndPropagatesInvalidConfigError() {
        List<SysDictDefine> savedDefines = new ArrayList<>();
        SysDictDefineMpService defineService = (SysDictDefineMpService) Proxy.newProxyInstance(
                RbacDictEndpointsTest.class.getClassLoader(),
                new Class<?>[]{SysDictDefineMpService.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "count":
                            return 0L;
                        case "save":
                            SysDictDefine define = (SysDictDefine) args[0];
                            define.setId(1L);
                            savedDefines.add(define);
                            return true;
                        case "toString":
                            return "FakeSysDictDefineMpService";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
        SysDictValueMpService valueService = (SysDictValueMpService) Proxy.newProxyInstance(
                RbacDictEndpointsTest.class.getClassLoader(),
                new Class<?>[]{SysDictValueMpService.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "toString":
                            return "FakeSysDictValueMpService";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
        DefaultDictValueStrategy defaultStrategy = new DefaultDictValueStrategy(valueService);
        DictMaskService maskService = new DictMaskServiceImpl(Arrays.asList(
                new PhoneMaskStrategy(), new EmailMaskStrategy(), new NameMaskStrategy(),
                new IdCardMaskStrategy(), new CustomMaskStrategy()));
        DictTypeService typeService = new DictTypeServiceImpl(Arrays.asList(
                new UserDictTypeStrategy(maskService), new DeptDictTypeStrategy(maskService),
                new RoleDictTypeStrategy(maskService)), maskService);
        DictValueService dictValueService = new DictValueServiceImpl(
                defineService, defaultStrategy, Collections.singletonList(defaultStrategy), null, typeService);
        RbacDictController controller = new RbacDictController(
                new DictDefineServiceImpl(defineService, dictValueService, null, maskService, typeService));

        Result<Boolean> result = controller.add(new DictDefineAddReq(
                "USER", "phone", "手机号", "TEXT", 20, null, null, false, true,
                new DictMaskConfig("PHONE", null, null), "13800138000", null));
        Assert.assertEquals(Boolean.TRUE, result.getData());
        Assert.assertEquals(1, savedDefines.size());
        Assert.assertEquals(Boolean.TRUE, savedDefines.get(0).getDisplayEncrypted());
        Assert.assertEquals(Boolean.FALSE, savedDefines.get(0).getStorageEncrypted());
        Assert.assertTrue(savedDefines.get(0).getMaskConfig().contains("\"type\":\"PHONE\""));

        try {
            controller.add(new DictDefineAddReq("DEPT", "phone", "部门电话", "TEXT", 20, null, null,
                    false, true, new DictMaskConfig("PHONE", null, null), null, null));
            Assert.fail("非 USER 类型开启展示加密应抛业务错误");
        } catch (BizException ex) {
            Assert.assertTrue(ex.getMessage().contains("不支持的展示加密类型"));
        }
        Assert.assertEquals("非法配置不应落库", 1, savedDefines.size());

        try {
            controller.add(new DictDefineAddReq("USER", "phone2", "手机号2", "TEXT", 20, null, null,
                    false, true, null, null, null));
            Assert.fail("缺少脱敏规则应抛业务错误");
        } catch (BizException ex) {
            Assert.assertTrue(ex.getMessage().contains("展示加密必须配置脱敏规则"));
        }
        Assert.assertEquals("非法配置不应落库", 1, savedDefines.size());
    }

    @Test
    public void dictEndpointRegistersUnderDictParentAndInheritsPermission() throws Exception {
        RbacDictController controller = new RbacDictController(null);
        HandlerMethod handler = new HandlerMethod(controller,
                RbacDictController.class.getMethod("add", DictDefineAddReq.class));
        Map<String, MenuApiEntity> rows = generateMenuRows(handler, "/rbac/dict/add");
        MenuApiEntity entity = rows.get("/rbac/dict/add");
        Assert.assertNotNull("应生成新增字典定义接口菜单项", entity);
        Assert.assertEquals("数据字典>新增字典定义", entity.getName());
        Assert.assertEquals("父路径应指向数据字典节点", "/rbac/dict", entity.getParentPath());
        Assert.assertEquals("作为非根子节点应以父权限为准",
                MenuTypeConstant.AuthType.PARENT.getCode(),
                new RbacMenuApiService(null).fillAuthType(1L));
    }
}
