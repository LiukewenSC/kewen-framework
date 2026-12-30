package com.cu.framework.boot.auth.rbac.config;

import com.cu.framework.auth.core.AuthDataAdaptor;
import com.cu.framework.auth.core.data.AuthDataHandler;
import com.cu.framework.auth.core.menu.AuthMenuHandler;
import com.cu.framework.auth.rbac.RbacAnnotationAuthHandler;
import com.cu.framework.auth.rbac.composite.AuthMenuStore;
import com.cu.framework.auth.rbac.composite.SysAuthMenuComposite;
import com.cu.framework.auth.rbac.composite.SysUserComposite;
import com.cu.framework.auth.rbac.composite.impl.MemoryExpiredAuthMenuStore;
import com.cu.framework.auth.rbac.dict.CustomMaskStrategy;
import com.cu.framework.auth.rbac.dict.DefaultDictValueStrategy;
import com.cu.framework.auth.rbac.dict.DeptDictTypeStrategy;
import com.cu.framework.auth.rbac.dict.DictMaskService;
import com.cu.framework.auth.rbac.dict.DictMaskStrategy;
import com.cu.framework.auth.rbac.dict.DictTypeService;
import com.cu.framework.auth.rbac.dict.DictTypeStrategy;
import com.cu.framework.auth.rbac.dict.DictValueService;
import com.cu.framework.auth.rbac.dict.DictValueStrategy;
import com.cu.framework.auth.rbac.dict.EmailMaskStrategy;
import com.cu.framework.auth.rbac.dict.IdCardMaskStrategy;
import com.cu.framework.auth.rbac.dict.NameMaskStrategy;
import com.cu.framework.auth.rbac.dict.PhoneMaskStrategy;
import com.cu.framework.auth.rbac.dict.RoleDictTypeStrategy;
import com.cu.framework.auth.rbac.dict.UserDictTypeStrategy;
import com.cu.framework.auth.rbac.extension.RbacCurrentUserService;
import com.cu.framework.auth.rbac.dict.RbacDictService;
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
     * 内置脱敏规则策略 Bean：PHONE/EMAIL/NAME/ID_CARD/CUSTOM。
     * DictMaskService 会按 @Order 收集容器中所有 DictMaskStrategy Bean，宿主自定义 Bean 可扩展新规则类型。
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
     * 内置字典类型策略 Bean：USER 支持展示加密，DEPT/ROLE 拒绝展示加密。
     * 宿主可声明自定义 DictTypeStrategy Bean 扩展自定义字典类型或覆盖内置类型（按 @Order 优先）。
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
     * 数据字典值分发服务：按字典类型选择值存储策略，统一完成校验/规范化/加解密/默认值兜底，
     * 展示脱敏与回写保护委托 DictTypeService（类型策略）处理。
     * 自定义 DictValueStrategy Bean 优先于默认存储策略。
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
     * 数据字典定义管理服务：负责定义 CRUD、默认值存储加解密、展示配置校验与删除级联清值；
     * 类型专属展示规则委托 DictTypeService，脱敏规则解析与归一化委托 DictMaskService。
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
