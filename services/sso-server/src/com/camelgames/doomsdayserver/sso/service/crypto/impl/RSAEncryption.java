package com.camelgames.doomsdayserver.sso.service.crypto.impl;

import com.camelgames.doomsdayserver.sso.service.crypto.Crypto;

import javax.crypto.Cipher;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * 一种非对称的加密方式
 */
public class RSAEncryption implements Crypto {

    private static final String ALGORITHM = "RSA";
    private static final String BASE64_PUBLIC_KEY = "MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBAIy7ZDec47BKa+mwoQDip2cTZyW6C9wr5cL1OrfsL6y+hJwMZqFBQzlYbTF3AToO6mI+9GAXaUpeFuUQ/V6WlYcCAwEAAQ==";
    private static final String BASE64_PRIVATE_KEY = "MIIBVQIBADANBgkqhkiG9w0BAQEFAASCAT8wggE7AgEAAkEAjLtkN5zjsEpr6bChAOKnZxNnJboL3CvlwvU6t+wvrL6EnAxmoUFDOVhtMXcBOg7qYj70YBdpSl4W5RD9XpaVhwIDAQABAkAvtlyMykEbhK+/Y+XCEhXlSVvAG6pns+5Kwa9tqcKkEtODyfdxjwTVpCTsnpg2x6zYkK6MI+Y0VS8Jl9Yk/pkZAiEA7i+830Ci1XRmcj0pv0bnW/56aRCUirHcdA1U3Hqv16sCIQCXQdAtV03UhgOdCzxGzsJDEd2aPqZdIrRQz50Rrv8tlQIhAL6Si3fE64QGAgHdVg2o2WwNjDuL/I2MCWsBT6iosRDJAiBktBOW7GZMFYF4YE+cUPHzV4SzufxnS8DDgMZxTJJmVQIhAIusA9/KlsfwhFy9RFf4XBxCkcP+gemKUEZLXqmznHLq";

    byte[] publicKeyBytes = Base64.getDecoder().decode(BASE64_PUBLIC_KEY);
    byte[] privateKeyBytes = Base64.getDecoder().decode(BASE64_PRIVATE_KEY);

    private KeyPair keyPair;

    public RSAEncryption() {
        // 获取RSA密钥对
        // 创建密钥工厂并生成密钥对象
        try {
            KeyFactory kf = KeyFactory.getInstance(ALGORITHM);
            PublicKey publicKey =  kf.generatePublic(new X509EncodedKeySpec(publicKeyBytes));
            PrivateKey privateKey = kf.generatePrivate(new PKCS8EncodedKeySpec(privateKeyBytes));
            this.keyPair = new KeyPair(publicKey, privateKey);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public byte[] encrypt(byte[] data) {
        try {
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.ENCRYPT_MODE, keyPair.getPrivate());
            return cipher.doFinal(data);
        } catch (Exception e) {
            throw new RuntimeException("RSA加密失败", e);
        }
    }

    @Override
    public byte[] decrypt(byte[] encryptedData) {
        try {
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.DECRYPT_MODE, keyPair.getPublic());
            return cipher.doFinal(encryptedData);
        } catch (Exception e) {
            throw new RuntimeException("RSA解密失败", e);
        }
    }

    public static void main(String[] args) throws NoSuchAlgorithmException {
        // KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        // keyPairGenerator.initialize(512); // 初始化密钥长度
        // KeyPair keyPair = keyPairGenerator.generateKeyPair();
        // PublicKey publicKey = keyPair.getPublic();
        // String base64PublicKey = Base64.getEncoder().encodeToString(publicKey.getEncoded());
        // System.err.println("PublicKey:" + base64PublicKey);
        // PrivateKey privateKey = keyPair.getPrivate();
        // String base64PrivateKey = Base64.getEncoder().encodeToString(privateKey.getEncoded());
        // System.out.println("PrivateKey:" + base64PrivateKey);
    }
}
