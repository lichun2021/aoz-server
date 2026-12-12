package com.camelgames.tools;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class JdkAES extends RequestCipher {

    @Override
    public byte[] decrypt(byte[] content, long secretKey) throws Exception {
        SecretKeySpec key = new SecretKeySpec(generateSecretKey(secretKey), "AES");
        Cipher cipher = Cipher.getInstance("AES");// 创建密码器
        cipher.init(Cipher.DECRYPT_MODE, key);// 初始化
        byte[] result = cipher.doFinal(content);
        return result; // 加密
    }

    @Override
    public byte[] encrypt(String content, long secretKey) throws Exception {
        SecretKeySpec key = new SecretKeySpec(generateSecretKey(secretKey), "AES");
        Cipher cipher = Cipher.getInstance("AES");// 创建密码器
        byte[] byteContent = content.getBytes("utf-8");
        cipher.init(Cipher.ENCRYPT_MODE, key);// 初始化
        byte[] result = cipher.doFinal(byteContent);
        return result; // 加密
    }

}
