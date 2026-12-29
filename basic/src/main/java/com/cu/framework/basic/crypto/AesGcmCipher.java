package com.cu.framework.basic.crypto;

import com.cu.framework.basic.exception.BizException;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 默认文本加解密实现：AES-256-GCM，随机 12 字节 IV，密文格式 v1:Base64(IV || ciphertext || tag)。
 * 密钥为 Base64 编码的 32 字节值，缺失或非法时在首次加解密时报错，不回退明文。
 *
 * @author kewen
 * @since 2026-12-29
 */
public class AesGcmCipher implements TextCipher {

    /** 密文版本前缀 */
    public static final String VERSION_PREFIX = "v1:";

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;
    private static final int KEY_LENGTH_BYTES = 32;

    private final String base64Key;
    private final SecureRandom secureRandom;
    private volatile SecretKeySpec secretKey;

    public AesGcmCipher(String base64Key) {
        this.base64Key = base64Key;
        this.secureRandom = new SecureRandom();
    }

    @Override
    public String encrypt(String plaintext) {
        if (plaintext == null || plaintext.isEmpty()) {
            throw new BizException("加密内容不能为空");
        }
        SecretKeySpec key = resolveKey();
        byte[] iv = new byte[IV_LENGTH];
        secureRandom.nextBytes(iv);
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] encrypted = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            byte[] payload = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, payload, 0, iv.length);
            System.arraycopy(encrypted, 0, payload, iv.length, encrypted.length);
            return VERSION_PREFIX + Base64.getEncoder().encodeToString(payload);
        } catch (GeneralSecurityException ex) {
            throw new BizException("字典值加密失败");
        }
    }

    @Override
    public String decrypt(String ciphertext) {
        if (ciphertext == null || ciphertext.isEmpty()) {
            throw new BizException("密文不能为空");
        }
        if (!ciphertext.startsWith(VERSION_PREFIX)) {
            throw new BizException("密文格式不支持");
        }
        byte[] payload;
        try {
            payload = Base64.getDecoder().decode(ciphertext.substring(VERSION_PREFIX.length()));
        } catch (IllegalArgumentException ex) {
            throw new BizException("密文格式不支持");
        }
        int tagLengthBytes = TAG_LENGTH_BITS / 8;
        if (payload.length <= IV_LENGTH + tagLengthBytes) {
            throw new BizException("密文格式不支持");
        }
        SecretKeySpec key = resolveKey();
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, payload, 0, IV_LENGTH));
            byte[] plain = cipher.doFinal(payload, IV_LENGTH, payload.length - IV_LENGTH);
            return new String(plain, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException ex) {
            throw new BizException("字典值解密失败");
        }
    }

    private SecretKeySpec resolveKey() {
        SecretKeySpec resolved = this.secretKey;
        if (resolved != null) {
            return resolved;
        }
        synchronized (this) {
            resolved = this.secretKey;
            if (resolved != null) {
                return resolved;
            }
            if (base64Key == null || base64Key.trim().isEmpty()) {
                throw new BizException("字典加密密钥未配置");
            }
            byte[] keyBytes;
            try {
                keyBytes = Base64.getDecoder().decode(base64Key.trim());
            } catch (IllegalArgumentException ex) {
                throw new BizException("字典加密密钥格式不正确");
            }
            if (keyBytes.length != KEY_LENGTH_BYTES) {
                throw new BizException("字典加密密钥必须为32字节的Base64编码");
            }
            resolved = new SecretKeySpec(keyBytes, "AES");
            this.secretKey = resolved;
            return resolved;
        }
    }
}
