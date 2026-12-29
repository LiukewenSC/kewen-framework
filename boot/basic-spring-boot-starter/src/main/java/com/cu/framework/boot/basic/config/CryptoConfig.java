package com.cu.framework.boot.basic.config;

import com.cu.framework.basic.crypto.AesGcmCipher;
import com.cu.framework.basic.crypto.TextCipher;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * 文本加解密组件自动装配：默认注册 AES-256-GCM 实现，宿主自定义 TextCipher Bean 优先
 *
 * @author kewen
 * @since 2026-12-29
 */
@AutoConfiguration
public class CryptoConfig {

    /**
     * 默认文本加解密组件：AES-256-GCM，密钥来自 cu.crypto.text-cipher-key；宿主自定义 TextCipher Bean 优先
     *
     * @param environment 环境配置
     * @return 文本加解密组件
     */
    @Bean
    @ConditionalOnMissingBean(TextCipher.class)
    TextCipher textCipher(Environment environment) {
        return new AesGcmCipher(environment.getProperty("cu.crypto.text-cipher-key"));
    }
}
