package com.cu.framework.boot.basic.config;

import com.cu.framework.basic.crypto.AesGcmCipher;
import com.cu.framework.basic.crypto.TextCipher;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 文本加解密组件自动装配契约：默认注册 AES 实现，宿主自定义同类型 Bean 时让位
 *
 * @author kewen
 * @since 2026-12-29
 */
public class CryptoConfigTest {

    private static final String KEY = Base64.getEncoder()
            .encodeToString("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));

    @Test
    public void registersDefaultTextCipher() {
        runner().run(context -> {
            assertNull(context.getStartupFailure());
            assertEquals(1, context.getBeansOfType(TextCipher.class).size());
            TextCipher textCipher = context.getBean(TextCipher.class);
            assertInstanceOf(AesGcmCipher.class, textCipher);
            String ciphertext = textCipher.encrypt("secret");
            assertNotEquals("secret", ciphertext);
            assertEquals("secret", textCipher.decrypt(ciphertext));
        });
    }

    @Test
    public void backsOffWhenCustomTextCipherProvided() {
        TextCipher custom = new TextCipher() {
            @Override
            public String encrypt(String plaintext) {
                return "custom:" + plaintext;
            }

            @Override
            public String decrypt(String ciphertext) {
                return ciphertext.substring("custom:".length());
            }
        };
        runner().withBean(TextCipher.class, () -> custom).run(context -> {
            assertNull(context.getStartupFailure());
            assertEquals(1, context.getBeansOfType(TextCipher.class).size());
            assertSame(custom, context.getBean(TextCipher.class));
        });
    }

    @Test
    public void missingKeyFailsOnlyWhenEncryptionUsed() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(CryptoConfig.class))
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    TextCipher textCipher = context.getBean(TextCipher.class);
                    RuntimeException ex = assertThrows(RuntimeException.class, () -> textCipher.encrypt("value"));
                    assertEquals("字典加密密钥未配置", ex.getMessage());
                });
    }

    private static ApplicationContextRunner runner() {
        return new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(CryptoConfig.class))
                .withPropertyValues("cu.crypto.text-cipher-key=" + KEY);
    }
}
