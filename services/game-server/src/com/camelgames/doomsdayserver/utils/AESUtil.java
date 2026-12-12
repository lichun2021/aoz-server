package com.camelgames.doomsdayserver.utils;

import java.nio.charset.Charset;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.List;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.camelgames.doomsdayserver.GameUtility;
import com.google.common.collect.Lists;
import com.google.common.primitives.Bytes;

public class AESUtil extends Coder {
    public static final String ALGORITHM = "AES";

    public static SecretKey generateKey() throws NoSuchAlgorithmException { // 生成密钥
        KeyGenerator secretGenerator = KeyGenerator.getInstance(ALGORITHM);
        SecureRandom secureRandom = new SecureRandom();
        secretGenerator.init(secureRandom);
        SecretKey secretKey = secretGenerator.generateKey();
        return secretKey;
    }
    
    static Charset charset = Charset.forName("UTF-8");
    public static byte[] encrypt(String content, SecretKey secretKey) throws InvalidKeyException, NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException { // 加密
        return aes(content.getBytes(charset),Cipher.ENCRYPT_MODE,secretKey);
    }

    public static String decrypt(byte[] contentArray, SecretKey secretKey) throws InvalidKeyException, NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException { // 解密
        byte[] result =  aes(contentArray,Cipher.DECRYPT_MODE,secretKey);
        return new String(result,charset);
    }

    private static byte[] aes(byte[] contentArray, int mode, SecretKey secretKey)
            throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(mode, secretKey);
        byte[] result = cipher.doFinal(contentArray);
        return result;
    }
    
    public static String getKeyStr(SecretKey key) throws Exception {
        return encryptBASE64(key.getEncoded());
    }
    
    public static void main(String[] args) {
        List<Integer> node = Lists.newArrayList(582,600);
        String content = GameUtility.convertListToString(node);  
        try {
            SecretKey gKey = generateKey();
            String keyStr = AESUtil.getKeyStr(gKey);
            System.out.println("密钥:" + keyStr);
            byte[] keyBytes = decryptBASE64(keyStr); 
             
            SecretKey secretKey = new SecretKeySpec(keyBytes, 0, keyBytes.length, "AES"); // 转换为AES专用密钥
            long timeStart = System.currentTimeMillis();
            byte[] encryptResult = encrypt(content, secretKey);
            long timeEnd = System.currentTimeMillis();
            List<Byte> l = Bytes.asList(encryptResult);
            System.out.println("加密后数据：" + l.toString());
            String decryptResult = decrypt(encryptResult,secretKey);
            System.out.println("解密后的结果为：" + decryptResult);
            System.out.println("加密用时：" + (timeEnd - timeStart));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
