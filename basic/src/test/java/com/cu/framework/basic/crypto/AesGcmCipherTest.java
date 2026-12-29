package com.cu.framework.basic.crypto;

import com.cu.framework.basic.exception.BizException;
import org.junit.Assert;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * 默认 AES-256-GCM 文本加解密测试
 *
 * @author kewen
 * @since 2026-12-29
 */
public class AesGcmCipherTest {

    private static final String KEY = Base64.getEncoder()
            .encodeToString("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));

    @Test
    public void encryptAndDecryptRoundTrip() {
        AesGcmCipher cipher = new AesGcmCipher(KEY);

        String ciphertext = cipher.encrypt("敏感信息-A001");

        Assert.assertTrue(ciphertext.startsWith(AesGcmCipher.VERSION_PREFIX));
        Assert.assertNotEquals("敏感信息-A001", ciphertext);
        Assert.assertEquals("敏感信息-A001", cipher.decrypt(ciphertext));
    }

    @Test
    public void encryptUsesRandomIv() {
        AesGcmCipher cipher = new AesGcmCipher(KEY);

        String first = cipher.encrypt("same-value");
        String second = cipher.encrypt("same-value");

        Assert.assertNotEquals(first, second);
        Assert.assertEquals("same-value", cipher.decrypt(first));
        Assert.assertEquals("same-value", cipher.decrypt(second));
    }

    @Test
    public void encryptLongPlaintextRoundTrip() {
        AesGcmCipher cipher = new AesGcmCipher(KEY);
        StringBuilder plaintext = new StringBuilder();
        for (int i = 0; i < 2000; i++) {
            plaintext.append('中');
        }

        String ciphertext = cipher.encrypt(plaintext.toString());

        Assert.assertTrue(ciphertext.length() > 2000);
        Assert.assertEquals(plaintext.toString(), cipher.decrypt(ciphertext));
    }

    @Test
    public void missingOrInvalidKeyFails() {
        assertBiz(() -> new AesGcmCipher(null).encrypt("value"), "字典加密密钥未配置");
        String wellFormed = AesGcmCipher.VERSION_PREFIX
                + Base64.getEncoder().encodeToString(new byte[40]);
        assertBiz(() -> new AesGcmCipher("   ").decrypt(wellFormed), "字典加密密钥未配置");
        assertBiz(() -> new AesGcmCipher("not-base64!!").encrypt("value"), "字典加密密钥格式不正确");
        String shortKey = Base64.getEncoder().encodeToString(new byte[16]);
        assertBiz(() -> new AesGcmCipher(shortKey).encrypt("value"),
                "字典加密密钥必须为32字节的Base64编码");
    }

    @Test
    public void tamperedOrUnknownCiphertextFails() {
        AesGcmCipher cipher = new AesGcmCipher(KEY);
        String ciphertext = cipher.encrypt("secret");
        byte[] payload = Base64.getDecoder().decode(
                ciphertext.substring(AesGcmCipher.VERSION_PREFIX.length()));
        payload[payload.length - 1] ^= 0x01;
        String tampered = AesGcmCipher.VERSION_PREFIX
                + Base64.getEncoder().encodeToString(payload);

        assertBiz(() -> cipher.decrypt(tampered), "字典值解密失败");
        assertBiz(() -> cipher.decrypt("v2:" + ciphertext.substring(3)), "密文格式不支持");
        assertBiz(() -> cipher.decrypt("plain-text"), "密文格式不支持");
        assertBiz(() -> cipher.decrypt("v1:not-base64!!"), "密文格式不支持");
        assertBiz(() -> cipher.decrypt(""), "密文不能为空");
    }

    private static void assertBiz(Runnable action, String expectedMessage) {
        try {
            action.run();
            Assert.fail("expected BizException: " + expectedMessage);
        } catch (BizException ex) {
            Assert.assertEquals(expectedMessage, ex.getMessage());
        }
    }
}
