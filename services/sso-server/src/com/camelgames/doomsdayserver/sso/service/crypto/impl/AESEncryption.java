package com.camelgames.doomsdayserver.sso.service.crypto.impl;

import com.camelgames.doomsdayserver.sso.service.crypto.Crypto;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 * 一种对称加密算法
 */
public class AESEncryption implements Crypto {

    private static final String ALGORITHM = "AES";
    private static final String MODE = "AES/CBC/PKCS5Padding";

    // Base64编码后的AES密钥 16字节，对应AES-128
    private static final String BASE64_KEY = "MkyhZCIF/8LLCoB+p7qETcmwZ9GREGICYf7YGEuNi0c=";
    // Base64编码后的初始化向量（IV），对于CBC模式是必需的，长度应与块大小相同（AES为16字节）
    private static final String BASE64_IV = "USa0WY4YikoDreg1Ih5+JA==";

    // 将Base64编码的密钥还原成字节数组
    private static final byte[] keyBytes = Base64.getDecoder().decode(BASE64_KEY);
    // 将Base64编码的IV还原成字节数组
    private static final byte[] ivBytes = Base64.getDecoder().decode(BASE64_IV);

    // 创建AES密钥对象
    private static final SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, ALGORITHM);
    private static final IvParameterSpec ivParameterSpec = new IvParameterSpec(ivBytes);

    // private final SecretKeySpec secretKey;

    public AESEncryption() {
        // secretKey = new SecretKeySpec(key.getBytes(), ALGORITHM);
    }

    @Override
    public byte[] encrypt(byte[] data) {
        try {
            Cipher cipher = Cipher.getInstance(MODE);
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);
            return cipher.doFinal(data);
        } catch (Exception e) {
            throw new RuntimeException("AES加密失败", e);
        }
    }

    @Override
    public byte[] decrypt(byte[] encryptedData) {
        try {
            Cipher cipher = Cipher.getInstance(MODE);
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);
            return cipher.doFinal(encryptedData);
        } catch (Exception e) {
            throw new RuntimeException("AES解密失败", e);
        }
    }

    public static void main(String[] args) {
        // SecureRandom secureRandom = new SecureRandom();
        // // 生成一个16字节的随机密钥，适用于AES-128
        // byte[] keyBytes = new byte[16];
        // secureRandom.nextBytes(keyBytes);
        // // 创建AES密钥对象
        // SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, "AES");
        // // 将密钥字节数组转换为Base64编码的字符串以便打印
        // String base64EncodedKey = Base64.getEncoder().encodeToString(secretKeySpec.getEncoded());
        // System.out.println("Base64 Encoded Key: " + base64EncodedKey);
        //
        // // 生成随机IV
        // byte[] ivBytes = new byte[16]; // 对于AES，IV通常是16字节
        // secureRandom.nextBytes(ivBytes);
        // IvParameterSpec ivParameterSpec = new IvParameterSpec(ivBytes);
        // // 将IV转换为Base64编码字符串
        // String base64EncodedIv = Base64.getEncoder().encodeToString(ivParameterSpec.getIV());
        // System.out.println("Base64 Encoded IV: " + base64EncodedIv);
    }
}
