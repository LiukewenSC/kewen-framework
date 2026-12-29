package com.cu.framework.auth.rbac.controller;

import com.cu.framework.auth.core.AuthMenu;
import com.cu.framework.auth.core.AuthMenuDoc;
import com.cu.framework.auth.core.menu.MenuApiEntity;
import com.cu.framework.auth.core.menu.MenuApiGeneratorProcessor;
import com.cu.framework.auth.rbac.extension.RbacMenuApiService;
import com.cu.framework.auth.rbac.model.MenuTypeConstant;
import com.cu.framework.auth.rbac.model.req.DictDefineAddReq;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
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
