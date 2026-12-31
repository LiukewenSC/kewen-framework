package com.cu.framework.boot.dict.config;

import com.cu.framework.basic.crypto.TextCipher;
import com.cu.framework.dict.service.DictDefineService;
import com.cu.framework.dict.service.DictMaskService;
import com.cu.framework.dict.service.DictPlainValueService;
import com.cu.framework.dict.service.DictTypeService;
import com.cu.framework.dict.service.DictValueService;
import com.cu.framework.dict.service.impl.DictDefineServiceImpl;
import com.cu.framework.dict.service.impl.DictMaskServiceImpl;
import com.cu.framework.dict.service.impl.DictPlainValueServiceImpl;
import com.cu.framework.dict.service.impl.DictTypeServiceImpl;
import com.cu.framework.dict.service.impl.DictValueServiceImpl;
import com.cu.framework.dict.strategy.mask.CustomMaskStrategy;
import com.cu.framework.dict.strategy.mask.DictMaskStrategy;
import com.cu.framework.dict.strategy.mask.EmailMaskStrategy;
import com.cu.framework.dict.strategy.mask.IdCardMaskStrategy;
import com.cu.framework.dict.strategy.mask.NameMaskStrategy;
import com.cu.framework.dict.strategy.mask.PasswordMaskStrategy;
import com.cu.framework.dict.strategy.mask.PhoneMaskStrategy;
import com.cu.framework.dict.strategy.type.DictTypeStrategy;
import com.cu.framework.dict.strategy.value.DefaultDictValueStrategy;
import com.cu.framework.dict.strategy.value.DictValueStrategy;
import com.cu.framework.dict.mp.service.SysDictDefineMpService;
import com.cu.framework.dict.mp.service.SysDictValueMpService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * 数据字典自动装配：装配持久层、默认存储策略、内置脱敏规则以及字典定义/值服务。
 * 不注册任何管理 Controller，独立应用在自有接口中调用字典服务。
 *
 * @author kewen
 * @since 2026-12-30
 */
@AutoConfiguration
@AutoConfigureAfter(DictScanConfig.class)
public class DictAutoConfiguration {

    /**
     * 默认字典值存储策略：任意非空类型读写 sys_dict_value
     */
    @Bean
    DefaultDictValueStrategy defaultDictValueStrategy(SysDictValueMpService sysDictValueMpService) {
        return new DefaultDictValueStrategy(sysDictValueMpService);
    }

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

    @Bean
    DictMaskStrategy passwordMaskStrategy() {
        return new PasswordMaskStrategy();
    }

    /**
     * 展示脱敏规则解析服务：收集所有 DictMaskStrategy Bean
     */
    @Bean
    DictMaskService dictMaskService(List<DictMaskStrategy> dictMaskStrategies) {
        return new DictMaskServiceImpl(dictMaskStrategies);
    }

    /**
     * 字典类型策略解析服务：收集核心兜底与宿主/RBAC 注册的类型策略 Bean
     */
    @Bean
    DictTypeService dictTypeService(List<DictTypeStrategy> dictTypeStrategies,
                                    DictMaskService dictMaskService) {
        return new DictTypeServiceImpl(dictTypeStrategies, dictMaskService);
    }

    /**
     * 字典值服务：自定义存储策略优先，默认策略兜底；TextCipher 缺失时仅在加解密时失败关闭
     */
    @Bean
    DictValueService dictValueService(SysDictDefineMpService sysDictDefineMpService,
                                      DefaultDictValueStrategy defaultDictValueStrategy,
                                      List<DictValueStrategy> dictValueStrategies,
                                      ObjectProvider<TextCipher> textCipherProvider,
                                      DictTypeService dictTypeService) {
        return new DictValueServiceImpl(sysDictDefineMpService, defaultDictValueStrategy,
                dictValueStrategies, textCipherProvider.getIfAvailable(), dictTypeService);
    }

    /**
     * 字典定义管理服务
     */
    @Bean
    DictDefineService dictDefineService(SysDictDefineMpService sysDictDefineMpService,
                                        DictValueService dictValueService,
                                        ObjectProvider<TextCipher> textCipherProvider,
                                        DictMaskService dictMaskService,
                                        DictTypeService dictTypeService) {
        return new DictDefineServiceImpl(sysDictDefineMpService, dictValueService,
                textCipherProvider.getIfAvailable(), dictMaskService, dictTypeService);
    }

    /**
     * 受信任的明文字典值服务：仅供宿主受信任适配层使用
     */
    @Bean
    DictPlainValueService dictPlainValueService(DictValueService dictValueService) {
        return new DictPlainValueServiceImpl(dictValueService);
    }
}
