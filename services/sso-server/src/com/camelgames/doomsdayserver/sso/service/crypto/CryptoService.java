package com.camelgames.doomsdayserver.sso.service.crypto;

import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCGetServerList;
import com.camelgames.doomsdayserver.sso.service.LoggerService;
import com.camelgames.doomsdayserver.sso.service.crypto.impl.AESDynamicEncryption;
import com.camelgames.doomsdayserver.sso.service.crypto.impl.AESEncryption;
import com.camelgames.doomsdayserver.sso.service.crypto.impl.RSAEncryption;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang.StringUtils;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CryptoService {

    public static CryptoService instance;

    public CryptoService() {
        instance = this;
    }

    public byte[] encrypt(String algorithm, String content) {
        return CryptoFactory.getInstance(algorithm).encrypt(content.getBytes(StandardCharsets.UTF_8));
    }

    public String decrypt(String algorithm, byte[] encryptedData) {
        return new String(CryptoFactory.getInstance(algorithm).decrypt(encryptedData), StandardCharsets.UTF_8);
    }

    public String encrypt(boolean isEnc, String algorithm, BaseResponseMessage message) {
        String enc = null;
        if (!isEnc) {
            return enc;
        }
        enc = Base64.getEncoder().encodeToString(encrypt(algorithm, message.toString()));
        return enc;
    }

    public RPCGetServerList.Request toRequest(String enc) {
        RPCGetServerList.Request request = new RPCGetServerList.Request();
        String dec = decrypt("AES_DYN", Base64.getDecoder().decode(enc));
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            request.updateFromJson(objectMapper.readTree(dec));
        } catch (Exception e) {
            LoggerService.error("toRequest decrypt error, data=" + enc, e);
            throw RPCExceptions.error(RPCErrorType.ErrorSSODecryptFailed, e.getCause().toString());
        }
        try {
            // 开发的authKey会有中文
            String authKey = request.authKey;
            if (StringUtils.isNotBlank(authKey)) {
                request.authKey = URLDecoder.decode(authKey, "UTF-8");
            }
        } catch (Exception e) {
            LoggerService.error("toRequest URL decode error, authKey=" + request.authKey, e);
        }
        return request;
    }

    public static void main(String[] args) {
        new CryptoService();
        String content = "青青子衿，悠悠我心";
        byte[] encryptedMessage = CryptoService.instance.encrypt("AES_DYN", content);
        System.out.println("Encrypted message: " + Base64.getEncoder().encodeToString(encryptedMessage));
        String decrypt = CryptoService.instance.decrypt("AES_DYN", encryptedMessage);
        System.out.println(decrypt);
        // content = "Bueq4c8l%2f2xxhD9G1gCkkcgKJPq7jbq0Q7y74RUXCQCZrt2IXo3yK68NUMUqTj%2flQFZ1ruLQxSY%2bdvj7QjaTv657zHwo%2f6sJZ65RNZaHFlczEAPHp0ZjDjPoQGukCWztBJOB7xH79Av04zQamEZwsI7Yny3vonuOo80Lym9lLQl1HRX5hBilnMLpMMSZI6gYMOzqQoz%2fe5n2rlAeopisqx1ioJr4LU8QB%2fT4FYP5KoIxNb9iJnbJHIXGvCFWrmYnoSp3ROOzKVhG%2bpnOcm81iQ%3d%3d";
        // // content = "xVPEtsunBk7QBxyn6fl8EzRZsnvlC9QhHKIaHT/rdf9RvCOSaazOKmYA7vjWhjTIwC8Gqh4N hs9N37wP9FzqSSgHZ6kfMzfvxPYWxNNHFv/2HdmHjVXlZeRlcDT7hhYGPQuYGcKY7DYQhxEY6f1CZVvbmBakK51EMuGkkE1d1HaXbyHh0XyDcBqCgTdNsQFGiqFYoIWlYkefxkomfiFGxO6e6OUo7ECAVTVs5EH5mMcaLloofbKe9Z618MFBxrm2MJyHJNNNWzNHPupA3/EAoKAQMq0IXYln9YP1VU7mQ=";
        // byte[] decode = Base64.getDecoder().decode(content);
        // decrypt = CryptoService.instance.decrypt("AES_DYN", decode);
        // System.out.println(decrypt);
        //
        
        // String encodedString = "mi8m5GDPmLct01all43hxh8tSoHFfg%2beAWKcbS1RwGmDENrvWg0Z1Dm%2bjXn%2f%2bdcx7NLkp5OpyrYOwTdmM51a%2bLp%2bDQXKgNOTvMoA5gShkUIxwIjFjS1Zep%2ft49I3yNp2DC9H2djXr83jPDi2Yo0T3maJuPX7rGglvK5mB2%2f%2f5LKaUhHF06risJJ4hVfY0%2bi51XM7iGKmDySnvYsfmvwl0VL%2bymjoIhZI7UIsiEOCm9GBLb2lYzYTe9U45QVyFZHXr%2bGVd0EQg8YAAU4EQLe0fA%3d%3d";
        // try {
        //     String decodedString = URLDecoder.decode(encodedString, "UTF-8");
        //     System.out.println(decodedString);
        // } catch (UnsupportedEncodingException e) {
        //     e.printStackTrace();
        // }
        // encodedString = "jQWJL9+N3Bg7ihVASsJW7Yal0pvLFB8r62ijZXnXA+jUNatGfIHPjcAfP5xEUh4/TI5yrnyBz3wEpQDPMQtpHE5dLOCftphjH4j2/dmdaQEmNC9DvMPLTKQ4mnqJewXS6JmE+yPe1qjDkfU3TOF2xoNEgbE8aUA/AUsKik82PaCj8l3pIe2o3+aK0hQsrpIfyghKQZoCviTPokzJk0fK2gczfDjD5t/woGIEJzBqY1aN4/rYidiGwD210ocqsv64gITx6z1tMW2fMTNsf1aNqQ==";
        // byte[] decode = Base64.getDecoder().decode(encodedString);
        // String decrypt = CryptoService.instance.decrypt("AES_DYN", decode);
        // System.out.println(decrypt);
    }

    public static class CryptoFactory {

        private static final Map<String, Crypto> cryptoMap = new ConcurrentHashMap<>();

        static {
            cryptoMap.put("AES", new AESEncryption());
            cryptoMap.put("AES_DYN", new AESDynamicEncryption());
            cryptoMap.put("RSA", new RSAEncryption());
        }

        public static Crypto getInstance(String name) {
            if (!cryptoMap.containsKey(name)) {
                throw new IllegalArgumentException("不支持的加密算法: " + name);
            }
            return cryptoMap.get(name);
        }
    }
}
