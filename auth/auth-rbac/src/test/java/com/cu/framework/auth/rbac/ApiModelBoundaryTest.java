package com.cu.framework.auth.rbac;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.spring.activerecord.Model;
import com.cu.framework.auth.rbac.controller.RbacCurrentUserController;
import com.cu.framework.auth.rbac.controller.RbacDeptController;
import com.cu.framework.auth.rbac.controller.RbacDictController;
import com.cu.framework.auth.rbac.controller.RbacMenuApiController;
import com.cu.framework.auth.rbac.controller.RbacMenuRouteController;
import com.cu.framework.auth.rbac.controller.RbacRoleController;
import com.cu.framework.auth.rbac.controller.RbacUserController;
import org.junit.Assert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.HashSet;
import java.util.Set;

/**
 * 接口模型边界检查：Controller 的请求/响应类型不得直接或间接暴露持久化实体
 *
 * @author kewen
 * @since 2026-12-26
 */
public class ApiModelBoundaryTest {

    private static final Class<?>[] CONTROLLERS = {
            RbacCurrentUserController.class,
            RbacDeptController.class,
            RbacDictController.class,
            RbacMenuApiController.class,
            RbacMenuRouteController.class,
            RbacRoleController.class,
            RbacUserController.class
    };

    @Test
    public void controllerEndpointInputsAndOutputsDoNotExposeEntities() {
        for (Class<?> controller : CONTROLLERS) {
            for (Method method : controller.getDeclaredMethods()) {
                if (!isEndpoint(method)) {
                    continue;
                }
                String context = controller.getSimpleName() + "#" + method.getName();
                assertNoEntity(method.getGenericReturnType(), context + " return", new HashSet<>());
                for (Type parameterType : method.getGenericParameterTypes()) {
                    assertNoEntity(parameterType, context + " parameter", new HashSet<>());
                }
            }
        }
    }

    private static boolean isEndpoint(Method method) {
        for (java.lang.annotation.Annotation annotation : method.getAnnotations()) {
            String name = annotation.annotationType().getSimpleName();
            if (name.endsWith("Mapping")) {
                return true;
            }
        }
        return false;
    }

    private static void assertNoEntity(Type type, String context, Set<Class<?>> visited) {
        if (type == null) {
            return;
        }
        if (type instanceof ParameterizedType parameterizedType) {
            assertNoEntity(parameterizedType.getRawType(), context, visited);
            for (Type argument : parameterizedType.getActualTypeArguments()) {
                assertNoEntity(argument, context, visited);
            }
            return;
        }
        if (type instanceof GenericArrayType arrayType) {
            assertNoEntity(arrayType.getGenericComponentType(), context, visited);
            return;
        }
        if (type instanceof WildcardType wildcardType) {
            for (Type bound : wildcardType.getUpperBounds()) {
                assertNoEntity(bound, context, visited);
            }
            for (Type bound : wildcardType.getLowerBounds()) {
                assertNoEntity(bound, context, visited);
            }
            return;
        }
        if (!(type instanceof Class<?> clazz)) {
            return;
        }
        if (clazz.isPrimitive() || clazz.getName().startsWith("java.")) {
            return;
        }
        Assert.assertFalse(context + " 使用了持久化实体 " + clazz.getName(), isForbidden(clazz));
        if (!clazz.getName().startsWith("com.cu.framework.") || !visited.add(clazz)) {
            return;
        }
        if (clazz.isEnum() || clazz.isInterface() || clazz.isAnnotation()) {
            return;
        }
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                assertNoEntity(field.getGenericType(),
                        context + " -> " + clazz.getSimpleName() + "." + field.getName(),
                        visited);
            }
            current = current.getSuperclass();
        }
    }

    private static boolean isForbidden(Class<?> clazz) {
        String name = clazz.getName();
        if (name.startsWith("com.cu.framework.auth.core.entity.")) {
            return false;
        }
        if (name.contains(".entity.") || name.contains(".mp.entity.")) {
            return true;
        }
        if (clazz.isAnnotationPresent(TableName.class)) {
            return true;
        }
        return Model.class.isAssignableFrom(clazz);
    }
}
