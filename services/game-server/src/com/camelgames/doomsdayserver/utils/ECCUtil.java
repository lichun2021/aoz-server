package com.camelgames.doomsdayserver.utils;

import java.security.Key;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import java.security.Security;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.NullCipher;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.primitives.Bytes;

public class ECCUtil extends Coder {
    
    public static final String ALGORITHM = "EC";
    public static final String PROVIDER = "BC";
    public static final String PUBLIC_KEY = "PUBLIC_KEY";
    public static final String PRIVATE_KEY = "PRIVATE_KEY";
    
    static {
        Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
    }

    /** 
     * 加密<br> 
     * 用私钥加密 
     *  
     * @param data 
     * @param key 
     * @return 
     * @throws Exception 
     */  
    public static byte[] encryptByPrivateKey(byte[] data, byte[] keyBytes)  
            throws Exception {  
  
        // 取得私钥  
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(keyBytes);  
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);  
        ECPrivateKey priKey = (ECPrivateKey) keyFactory
                .generatePrivate(pkcs8KeySpec);  
  
        return encryptByPrivateKey(data, priKey);
    }
    
    public static byte[] encryptByPrivateKey(byte[] data, String key)  
            throws Exception {
     // 对密钥解密  
        byte[] keyBytes = decryptBASE64(key); 
        return encryptByPrivateKey(data, keyBytes);
    }
    
    public static byte[] encryptByPrivateKey(byte[] data, ECPrivateKey priKey) throws Exception  {
     // 对数据加密  
        Cipher cipher = new NullCipher();  
        cipher.init(Cipher.ENCRYPT_MODE, priKey);  
  
        return cipher.doFinal(data);  
    }
    
    /** 
     * 加密<br> 
     * 用公钥加密 
     *  
     * @param data 
     * @param key 
     * @return 
     * @throws Exception 
     */  
    public static byte[] encryptByPublicKey(byte[] data, byte[] keyBytes)  
            throws Exception {  
         
        // 取得公钥  
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(keyBytes);  
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);  
        ECPublicKey pubKey = (ECPublicKey) keyFactory
                .generatePublic(x509KeySpec);
  
        return encryptByPublicKey(data, pubKey);
    }
    
    public static byte[] encryptByPublicKey(byte[] data, String key)  
            throws Exception {
     // 对公钥解密  
        byte[] keyBytes = decryptBASE64(key); 
        return encryptByPublicKey(data, keyBytes);
    }
    
    public static byte[] encryptByPublicKey(byte[] data, ECPublicKey pubKey)  
            throws Exception {
     // 对数据加密  
        Cipher cipher = new NullCipher();
        cipher.init(Cipher.ENCRYPT_MODE, pubKey);
  
        return cipher.doFinal(data);  
    }
    
    
    public static byte[] decryptByPublicKey(byte[] data, String key)  
            throws Exception { 

        // 对密钥解密  
        byte[] keyBytes = decryptBASE64(key); 
        
        return decryptByPublicKey(data, keyBytes);
    }
    
    public static byte[] decryptByPublicKey(byte[] data, ECPublicKey pubKey)  
            throws Exception { 
     // 对数据解密  
        Cipher cipher = new NullCipher();  
        cipher.init(Cipher.DECRYPT_MODE, pubKey);  
  
        return cipher.doFinal(data);  
    }
    /** 
     * 解密<br> 
     * 用公钥解密 
     *  
     * @param data 
     * @param key 
     * @return 
     * @throws Exception 
     */  
    public static byte[] decryptByPublicKey(byte[] data, byte[] keyBytes)  
            throws Exception {   
  
        // 取得公钥  
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(keyBytes);  
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);  
        ECPublicKey pubKey = (ECPublicKey) keyFactory
                .generatePublic(x509KeySpec);
  
        return decryptByPublicKey(data, pubKey);
    }
    
    
    /**
     * 解密
     * @param data
     * @param privateKey
     * @return
     * @throws Exception
     */
    public static byte[] decryptByPrivateKey(byte[] data, String privateKey) throws Exception {
        byte[] keyBytes = decryptBASE64(privateKey);
 
        return decryptByPrivateKey(data, keyBytes);
    }
    
    public static byte[] decryptByPrivateKey(byte[] data, ECPrivateKey priKey) throws Exception {
        // 对数据解密  
        Cipher cipher = new NullCipher();
        cipher.init(Cipher.DECRYPT_MODE, priKey);
  
        return cipher.doFinal(data);  
    }
    
    
    /** 
     * 解密<br> 
     * 用私钥解密 
     *  
     * @param data 
     * @param key 
     * @return 
     * @throws Exception 
     */  
    public static byte[] decryptByPrivateKey(byte[] data, byte[] keyBytes)  
            throws Exception {  
        // 对密钥解密  
        // 取得私钥  
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(keyBytes);  
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);  
        ECPrivateKey priKey = (ECPrivateKey) keyFactory
                .generatePrivate(pkcs8KeySpec);
  
        return decryptByPrivateKey(data, priKey);
    }
    
    
    
    public static Map<String, Object> getGenerateKey() throws NoSuchProviderException, NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(ALGORITHM, PROVIDER);
        keyPairGenerator.initialize(256, new SecureRandom());
        KeyPair kp = keyPairGenerator.generateKeyPair();
        ECPublicKey publicKey = (ECPublicKey) kp.getPublic();
        ECPrivateKey privateKey = (ECPrivateKey) kp.getPrivate();
        Map<String, Object> map = new HashMap<>();
 
        map.put(PRIVATE_KEY, privateKey);
        map.put(PUBLIC_KEY, publicKey);
        return map;
    }
    
    /** 
     * 取得私钥 
     *  
     * @param keyMap 
     * @return 
     * @throws Exception 
     */  
    public static String getPrivateKey(Map<String, Object> keyMap)  
            throws Exception {  
        Key key = (Key) keyMap.get(PRIVATE_KEY);  
  
        return encryptBASE64(key.getEncoded());  
    }  
  
    /** 
     * 取得公钥 
     *  
     * @param keyMap 
     * @return 
     * @throws Exception 
     */  
    public static String getPublicKey(Map<String, Object> keyMap)  
            throws Exception {  
        Key key = (Key) keyMap.get(PUBLIC_KEY);  
  
        return encryptBASE64(key.getEncoded());  
    } 
    
    
    public static void main(String[] args) {
        try {
            Map<String, Object> keyMap = ECCUtil.getGenerateKey();
            System.out.println(keyMap.toString());
            String publicKey = ECCUtil.getPublicKey(keyMap);  
            String privateKey = ECCUtil.getPrivateKey(keyMap); 
            System.err.println("公钥: \n\r" + publicKey);  
            System.err.println("私钥： \n\r" + privateKey);
            
            System.err.println("私钥加密——公钥解密");
            long time = Time.nowLong();
            byte[] keyBytes = decryptBASE64(privateKey);
            PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(keyBytes);  
            KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);  
            ECPrivateKey priKey = (ECPrivateKey) keyFactory
                    .generatePrivate(pkcs8KeySpec); 
            System.err.println("解析key耗时：" + (Time.nowLong() - time));
            List<Integer> node = Lists.newArrayList(582,600);
            String inputStr = GameUtility.convertListToString(node);  
            byte[] data = inputStr.getBytes(); 

            time = Time.nowLong();
            byte[] encodedData = ECCUtil.encryptByPrivateKey(data, priKey);  
            System.err.println("加密耗时:" + (Time.nowLong() - time));
            List<Byte> l = Bytes.asList(encodedData);
            System.err.println("加密后数据：" + l.toString());
            
            time = Time.nowLong();
            byte[] decodedData = ECCUtil  
                    .decryptByPublicKey(encodedData, publicKey);  
            System.err.println("解密耗时:" + (Time.nowLong() - time));
            String outputStr = new String(decodedData);  
            System.err.println("加密前: " + inputStr + "\n\r" + "解密后: " + outputStr);
            List<Integer> outNode = GameUtility.convertStringToList(outputStr, Integer.class);
            System.err.println("outNode : " + outNode.toString());
            
        } catch (Exception ex) {
            
        }
        
    }
}
