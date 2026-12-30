package com.cu.framework.boot.auth.rbac.config;

import com.cu.framework.auth.core.AuthDataAdaptor;
import com.cu.framework.auth.core.data.AuthDataHandler;
import com.cu.framework.auth.core.menu.AuthMenuHandler;
import com.cu.framework.auth.rbac.RbacAnnotationAuthHandler;
import com.cu.framework.auth.rbac.composite.AuthMenuStore;
import com.cu.framework.auth.rbac.composite.SysAuthMenuComposite;
import com.cu.framework.auth.rbac.composite.SysUserComposite;
import com.cu.framework.auth.rbac.composite.impl.MemoryExpiredAuthMenuStore;
import com.cu.framework.auth.rbac.dict.DeptDictTypeStrategy;
import com.cu.framework.auth.rbac.dict.RoleDictTypeStrategy;
import com.cu.framework.auth.rbac.dict.UserDictTypeStrategy;
import com.cu.framework.auth.rbac.extension.RbacCurrentUserService;
import com.cu.framework.auth.rbac.extension.RbacMenuApiService;
import com.cu.framework.auth.rbac.extension.RbacOrganizationService;
import com.cu.framework.auth.rbac.mp.service.SysDeptMpService;
import com.cu.framework.auth.rbac.mp.service.SysMenuApiMpService;
import com.cu.framework.auth.rbac.mp.service.SysRoleMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserCredentialMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserDeptMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserRoleMpService;
import com.cu.framework.boot.auth.core.config.AuthCoreConfig;
import com.cu.framework.boot.dict.config.DictAutoConfiguration;
import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.strategy.type.DictTypeStrategy;
import com.cu.framework.dict.service.DictValueService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * RBAC 自动装配：RBAC 本体 Bean、组织服务与 USER/DEPT/ROLE 字典类型策略；
 * 通用字典 Bean 由 dict-spring-boot-starter 装配。
 *
 * @author kewen
 * @since 2023-12-28
 */
@AutoConfiguration
@AutoConfigureAfter({AuthCoreConfig.class, AuthRbacScanConfig.class, DictAutoConfiguration.class})
public class AuthRbacConfig {

    /**
     * 注解权限处理器
     * 在引入了<cu-auth-impl> 依赖的情况下配置
     * 在系统中没有自定义AnnotationAuthHandler时配置
     */
    @Bean
    @ConditionalOnMissingBean(AuthMenuHandler.class)
    public RbacAnnotationAuthHandler annotationAuthHandler(SysAuthMenuComposite sysAuthMenuComposite) {
        return new RbacAnnotationAuthHandler(sysAuthMenuComposite);
    }

    /**
     * 调用服务，可以从这里调用，就不再需要从注解 @AuthDataAuthEdit上执行了，提供了第二种可能
     */
    @Bean
    public AuthDataAdaptor authDataAdaptor(AuthDataHandler authDataHandler) {
        return new AuthDataAdaptor(authDataHandler);
    }

    @Bean
    RbacCurrentUserService rbacCurrentUserService(
            SysUserComposite sysUserComposite, PasswordEncoder passwordEncoder) {
        return new RbacCurrentUserService(sysUserComposite, passwordEncoder);
    }

    /**
     * 菜单API服务
     */
    @Bean
    RbacMenuApiService rbacMenuApiService(SysMenuApiMpService sysMenuApiMpService) {
        return new RbacMenuApiService(sysMenuApiMpService);
    }

    /**
     * 组织机构关联服务：用户-部门、角色-用户关联维护与部门层级/删除守卫
     */
    @Bean
    RbacOrganizationService rbacOrganizationService(
            SysUserMpService sysUserMpService,
            SysRoleMpService sysRoleMpService,
            SysDeptMpService sysDeptMpService,
            SysUserDeptMpService sysUserDeptMpService,
            SysUserRoleMpService sysUserRoleMpService,
            SysUserCredentialMpService sysUserCredentialMpService,
            PasswordEncoder passwordEncoder,
            DictValueService dictValueService) {
        return new RbacOrganizationService(
                sysUserMpService,
                sysRoleMpService,
                sysDeptMpService,
                sysUserDeptMpService,
                sysUserRoleMpService,
                sysUserCredentialMpService,
                passwordEncoder,
                dictValueService);
    }

    /**
     * RBAC 内置字典类型策略：USER 支持展示加密，DEPT/ROLE 拒绝展示加密。
     * 宿主可声明自定义 DictTypeStrategy Bean 扩展自定义字典类型或覆盖内置类型（按 @Order 优先）。
     */
    @Bean
    DictTypeStrategy userDictTypeStrategy(DictMaskService dictMaskService) {
        return new UserDictTypeStrategy(dictMaskService);
    }

    @Bean
    DictTypeStrategy deptDictTypeStrategy(DictMaskService dictMaskService) {
        return new DeptDictTypeStrategy(dictMaskService);
    }

    @Bean
    DictTypeStrategy roleDictTypeStrategy(DictMaskService dictMaskService) {
        return new RoleDictTypeStrategy(dictMaskService);
    }

    /**
     * 菜单存储，可以基于内存或redis实现
     */
    @Bean
    @ConditionalOnMissingBean(AuthMenuStore.class)
    AuthMenuStore authMenuStore() {
        return new MemoryExpiredAuthMenuStore();
    }
}
