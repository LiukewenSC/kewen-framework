package com.cu.framework.sample.authcore;

import com.cu.framework.sample.authcore.web.AssetController;
import com.cu.framework.sample.authcore.web.AuthDataAdminController;
import com.cu.framework.sample.authcore.web.ClassLevelController;
import com.cu.framework.sample.authcore.web.ClassNoDocController;
import com.cu.framework.sample.authcore.web.DemoMetaController;
import com.cu.framework.sample.authcore.web.DeptInheritController;
import com.cu.framework.sample.authcore.web.MethodLevelController;
import com.cu.framework.sample.authcore.web.OpenController;
import com.cu.framework.sample.authcore.web.ProbeController;
import com.cu.framework.sample.authcore.web.WorkOrderController;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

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
 * API model boundary test: controller request/response types must not expose persistence entities.
 *
 * @author kewen
 * @since 2026-12-26
 */
public class ApiModelBoundaryTest {

    private static final Class<?>[] CONTROLLERS = {
            AssetController.class,
            AuthDataAdminController.class,
            ClassLevelController.class,
            ClassNoDocController.class,
            DemoMetaController.class,
            DeptInheritController.class,
            MethodLevelController.class,
            OpenController.class,
            ProbeController.class,
            WorkOrderController.class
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
            if (annotation.annotationType().getSimpleName().endsWith("Mapping")) {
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
        Assertions.assertFalse(isForbidden(clazz), context + " uses persistence entity " + clazz.getName());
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
                        context + " -> " + clazz.getSimpleName() + "." + field.getName(), visited);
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
        return false;
    }
}
