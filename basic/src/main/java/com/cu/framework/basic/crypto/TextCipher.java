package com.cu.framework.basic.crypto;

/**
 * 文本加解密组件扩展点：只处理字符串，不绑定具体业务模型。
 * 宿主可提供自定义实现替换默认 AES 实现，后续可扩展为密钥轮换或 KMS 接入。
 *
 * @author kewen
 * @since 2026-12-29
 */
public interface TextCipher {

    /**
     * 加密明文
     *
     * @param plaintext 明文
     * @return 密文
     */
    String encrypt(String plaintext);

    /**
     * 解密密文
     *
     * @param ciphertext 密文
     * @return 明文
     */
    String decrypt(String ciphertext);
}
