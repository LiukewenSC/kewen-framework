package com.cu.framework.boot.auth.rbac.config;

import com.cu.framework.auth.core.AuthDataAdaptor;
import com.cu.framework.auth.core.data.AuthDataHandler;
import com.cu.framework.auth.core.menu.AuthMenuHandler;
import com.cu.framework.auth.rbac.RbacAnnotationAuthHandler;
import com.cu.framework.auth.rbac.composite.AuthMenuStore;
import com.cu.framework.auth.rbac.composite.SysAuthMenuComposite;
import com.cu.framework.auth.rbac.composite.SysUserComposite;
import com.cu.framework.auth.rbac.composite.impl.MemoryExpiredAuthMenuStore;
import com.cu.framework.auth.rbac.extension.DefaultDictValueStrategy;
import com.cu.framework.auth.rbac.extension.DictValueService;
import com.cu.framework.auth.rbac.extension.DictValueStrategy;
import com.cu.framework.auth.rbac.extension.RbacCurrentUserService;
import com.cu.framework.auth.rbac.extension.RbacDictService;
import com.cu.framework.auth.rbac.extension.RbacMenuApiService;
import com.cu.framework.auth.rbac.extension.RbacOrganizationService;
import com.cu.framework.auth.rbac.mp.service.SysDeptMpService;
import com.cu.framework.auth.rbac.mp.service.SysDictDefineMpService;
import com.cu.framework.auth.rbac.mp.service.SysDictValueMpService;
import com.cu.framework.auth.rbac.mp.service.SysMenuApiMpService;
import com.cu.framework.auth.rbac.mp.service.SysRoleMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserCredentialMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserDeptMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserMpService;
import com.cu.framework.auth.rbac.mp.service.SysUserRoleMpService;
import com.cu.framework.basic.crypto.TextCipher;
import com.cu.framework.boot.auth.core.config.AuthCoreConfig;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

/**
 *  impl 实现相关
 *  有了子包才有此处配置
 * @author kewen
 * @since 2023-12-28
 */
@AutoConfiguration
@AutoConfigureAfter({AuthCoreConfig.class, AuthRbacScanConfig.class})
public class AuthRbacConfig {

    /**
     * 注解权限处理器
     * 在引入了<cu-auth-impl> 依赖的情况下配置
     * 在系统中没有自定义AnnotationAuthHandler时配置
     * @return
     */
    @Bean
    @ConditionalOnMissingBean(AuthMenuHandler.class)
    public RbacAnnotationAuthHandler annotationAuthHandler(SysAuthMenuComposite sysAuthMenuComposite){
        return new RbacAnnotationAuthHandler(sysAuthMenuComposite);
    }

    /**
     * 调用服务，可以从这里调用，就不再需要从注解 @AuthDataAuthEdit上执行了，提供了第二种可能
     * @return
     */
    @Bean
    public AuthDataAdaptor authDataAdaptor(AuthDataHandler authDataHandler){
        return new AuthDataAdaptor(authDataHandler);
    }

    @Bean
    RbacCurrentUserService rbacCurrentUserService(
            SysUserComposite sysUserComposite, PasswordEncoder passwordEncoder){
        return new RbacCurrentUserService(sysUserComposite, passwordEncoder);
    }
    /**
     * 菜单API服务
     * @return
     */
    @Bean
    RbacMenuApiService rbacMenuApiService(SysMenuApiMpService sysMenuApiMpService){
        return new RbacMenuApiService(sysMenuApiMpService);
    }

    /**
     * 组织机构关联服务：用户-部门、角色-用户关联维护与部门层级/删除守卫
     * @return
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
     * 默认字典值策略：读写 sys_dict_value，支持 USER / DEPT / ROLE；自定义策略 Bean 优先
     * @return
     */
    @Bean
    DefaultDictValueStrategy defaultDictValueStrategy(SysDictValueMpService sysDictValueMpService) {
        return new DefaultDictValueStrategy(sysDictValueMpService);
    }

    /**
     * 数据字典值分发服务：按定义类型选择策略，提供替换、批量装配与清理入口
     * @return
     */
    @Bean
    DictValueService dictValueService(SysDictDefineMpService sysDictDefineMpService,
                                      DefaultDictValueStrategy defaultDictValueStrategy,
                                      List<DictValueStrategy> dictValueStrategies,
                                      TextCipher textCipher) {
        return new DictValueService(sysDictDefineMpService, defaultDictValueStrategy, dictValueStrategies,
                textCipher);
    }

    /**
     * 数据字典定义管理服务
     * @return
     */
    @Bean
    RbacDictService rbacDictService(SysDictDefineMpService sysDictDefineMpService,
                                    DictValueService dictValueService,
                                    TextCipher textCipher) {
        return new RbacDictService(sysDictDefineMpService, dictValueService, textCipher);
    }

    /**
     * 菜单存储，可以基于内存或redis实现
     * @return
     */
    @Bean
    @ConditionalOnMissingBean(AuthMenuStore.class)
    AuthMenuStore authMenuStore(){
        return new MemoryExpiredAuthMenuStore();
    }
}
