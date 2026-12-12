package com.camelgames.doomsdayserver.idcard;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class AESCipher {
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES";

    private static final String KEY = "WAOSecretKey";

    public static String encrypt(String input) {
        return execute(input, KEY, Cipher.ENCRYPT_MODE);
    }

    public static String decrypt(String input) {
        return execute(input, KEY, Cipher.DECRYPT_MODE);
    }

    private static String execute(String input, String key, int mode) {
        try {
            Key secretKey = generateKey(key);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(mode, secretKey);

            if (mode == Cipher.ENCRYPT_MODE) {
                byte[] inputBytes = input.getBytes();
                byte[] encryptedBytes = cipher.doFinal(inputBytes);
                return Base64.getEncoder().encodeToString(encryptedBytes);
            } else {
                byte[] inputBytes = Base64.getDecoder().decode(input);
                byte[] outputBytes = cipher.doFinal(inputBytes);
                return new String(outputBytes);
            }

        } catch (Exception e) {
            throw new RuntimeException("Error in executing AES operation.", e);
        }
    }

    private static Key generateKey(String key) throws NoSuchAlgorithmException {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
        SecureRandom secureRandom = SecureRandom.getInstance("SHA1PRNG");
        secureRandom.setSeed(key.getBytes());
        keyGenerator.init(128, secureRandom);
        return keyGenerator.generateKey();
    }

    // 使用 AESCipher 工具类进行字符串的加密和解密：
    public static void main(String[] args) {
        String name = "袁小东";
        String number = "510105200007123016";
        // Lcft15NFCodw24Zx+GWd3Q==
        String secretKey = "ThisIsASecretKey"; // 使用一个安全的密钥

        String encryptedName = AESCipher.encrypt(name);
        String encryptedNumber = AESCipher.encrypt(number);

        System.out.println(encryptedName);
        System.out.println(encryptedNumber);



        // 加密
        // String encryptedText = AESCipher.encrypt(input);
        // System.out.println("Encrypted: " + encryptedText + ", size=" +
        // encryptedText.length());
        long time = System.currentTimeMillis();
        // 解密
        String nameText = AESCipher.decrypt(encryptedName);
        System.out.println("Decrypted: " + nameText + " size:" + nameText.length());

        String numText = AESCipher.decrypt(encryptedNumber);
        System.out.println("Decrypted: " + numText + " size:" + numText.length());
        System.out.println("time : " + (System.currentTimeMillis() - time));
    }
}
