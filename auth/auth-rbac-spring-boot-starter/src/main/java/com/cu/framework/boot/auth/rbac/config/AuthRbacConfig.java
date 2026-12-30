package com.cu.framework.boot.auth.rbac.config;

import com.cu.framework.auth.core.AuthDataAdaptor;
import com.cu.framework.auth.core.data.AuthDataHandler;
import com.cu.framework.auth.core.menu.AuthMenuHandler;
import com.cu.framework.auth.rbac.RbacAnnotationAuthHandler;
import com.cu.framework.auth.rbac.composite.AuthMenuStore;
import com.cu.framework.auth.rbac.composite.SysAuthMenuComposite;
import com.cu.framework.auth.rbac.composite.SysUserComposite;
import com.cu.framework.auth.rbac.composite.impl.MemoryExpiredAuthMenuStore;
import com.cu.framework.auth.rbac.extension.CustomMaskStrategy;
import com.cu.framework.auth.rbac.extension.DefaultDictValueStrategy;
import com.cu.framework.auth.rbac.extension.DeptDictTypeStrategy;
import com.cu.framework.auth.rbac.extension.DictMaskService;
import com.cu.framework.auth.rbac.extension.DictMaskStrategy;
import com.cu.framework.auth.rbac.extension.DictTypeService;
import com.cu.framework.auth.rbac.extension.DictTypeStrategy;
import com.cu.framework.auth.rbac.extension.DictValueService;
import com.cu.framework.auth.rbac.extension.DictValueStrategy;
import com.cu.framework.auth.rbac.extension.EmailMaskStrategy;
import com.cu.framework.auth.rbac.extension.IdCardMaskStrategy;
import com.cu.framework.auth.rbac.extension.NameMaskStrategy;
import com.cu.framework.auth.rbac.extension.PhoneMaskStrategy;
import com.cu.framework.auth.rbac.extension.RoleDictTypeStrategy;
import com.cu.framework.auth.rbac.extension.UserDictTypeStrategy;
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
     * 内置脱敏策略：PHONE/EMAIL/NAME/ID_CARD/CUSTOM，宿主自定义 Bean 可扩展规则类型
     * @return
     */
    @Bean
    DictMaskStrategy phoneMaskStrategy() {
        return new PhoneMaskStrategy();
    }

    @Bean
    DictMaskStrategy emailMaskStrategy() {
        return new EmailMaskStrategy();
    }

    @Bean
    DictMaskStrategy nameMaskStrategy() {
        return new NameMaskStrategy();
    }

    @Bean
    DictMaskStrategy idCardMaskStrategy() {
        return new IdCardMaskStrategy();
    }

    @Bean
    DictMaskStrategy customMaskStrategy() {
        return new CustomMaskStrategy();
    }

    /**
     * 展示脱敏规则解析服务：按顺序收集策略，校验配置并执行脱敏
     * @return
     */
    @Bean
    DictMaskService dictMaskService(List<DictMaskStrategy> dictMaskStrategies) {
        return new DictMaskService(dictMaskStrategies);
    }

    /**
     * 字典类型策略：USER 支持展示加密，DEPT/ROLE 不支持；宿主自定义类型 Bean 可扩展
     * @return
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
     * 字典类型策略解析服务：按字典类型分发类型专属规则，未注册类型使用兜底策略
     * @return
     */
    @Bean
    DictTypeService dictTypeService(List<DictTypeStrategy> dictTypeStrategies,
                                    DictMaskService dictMaskService) {
        return new DictTypeService(dictTypeStrategies, dictMaskService);
    }

    /**
     * 数据字典值分发服务：按定义类型选择策略，提供替换、批量装配与清理入口
     * @return
     */
    @Bean
    DictValueService dictValueService(SysDictDefineMpService sysDictDefineMpService,
                                      DefaultDictValueStrategy defaultDictValueStrategy,
                                      List<DictValueStrategy> dictValueStrategies,
                                      TextCipher textCipher,
                                      DictTypeService dictTypeService) {
        return new DictValueService(sysDictDefineMpService, defaultDictValueStrategy, dictValueStrategies,
                textCipher, dictTypeService);
    }

    /**
     * 数据字典定义管理服务
     * @return
     */
    @Bean
    RbacDictService rbacDictService(SysDictDefineMpService sysDictDefineMpService,
                                    DictValueService dictValueService,
                                    TextCipher textCipher,
                                    DictMaskService dictMaskService,
                                    DictTypeService dictTypeService) {
        return new RbacDictService(sysDictDefineMpService, dictValueService, textCipher,
                dictMaskService, dictTypeService);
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
