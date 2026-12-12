package com.camelgames.doomsdayserver.sso.service.crypto.impl;

import com.camelgames.doomsdayserver.sso.service.LoggerService;
import com.camelgames.doomsdayserver.sso.service.crypto.Crypto;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

/**
 * 一种对称加密算法
 */
public class AESDynamicEncryption implements Crypto {

    private static final String ALGORITHM = "AES";
    private static final String MODE = "AES/CBC/PKCS5Padding";

    // Base64编码后的原始AES密钥和IV
    private static final String BASE64_KEY = "MkyhZCIF/8LLCoB+p7qETcmwZ9GREGICYf7YGEuNi0c=";
    private static final String BASE64_IV = "USa0WY4YikoDreg1Ih5+JA==";

    // 将Base64编码的密钥和IV还原成字节数组
    private static final byte[] originalKeyBytes = Base64.getDecoder().decode(BASE64_KEY);
    private static final byte[] originalIvBytes = Base64.getDecoder().decode(BASE64_IV);

    @Override
    public byte[] encrypt(byte[] data) {
        try {
            Seed seed = getSeed(0);
            byte[] key = xorByteArray(originalKeyBytes, intToByte(seed.a));
            byte[] iv = xorByteArray(originalIvBytes, intToByte(seed.b));
            Cipher cipher = Cipher.getInstance(MODE);
            LoggerService.debug("AESDynamicEncryption encrypt key: {}, iv: {}", key, iv);
            cipher.init(Cipher.ENCRYPT_MODE,
                    new SecretKeySpec(key, ALGORITHM),
                    new IvParameterSpec(iv));
            return cipher.doFinal(data);
        } catch (Exception e) {
            throw new RuntimeException("AES加密失败", e);
        }
    }

    @Override
    public byte[] decrypt(byte[] encryptedData) {
        try {
            Exception e = null;
            // 如果解密失败，将尝试一分钟前的时间重新计算动态密钥和IV（根据需求）
            byte[] decryptedData = null;
            // 最多重试一次
            for (int i = 0; i <= 1; i++) {
                Seed seed = getSeed(i);
                byte[] key = xorByteArray(originalKeyBytes, intToByte(seed.a));
                byte[] iv = xorByteArray(originalIvBytes, intToByte(seed.b));
                Cipher cipher = Cipher.getInstance(MODE);
                cipher.init(Cipher.DECRYPT_MODE,
                        new SecretKeySpec(key, ALGORITHM),
                        new IvParameterSpec(iv));
                try {
                    // 尝试解密数据
                    decryptedData = cipher.doFinal(encryptedData);
                    LoggerService.debug("enc-log AESDynamicEncryption decrypt key: {}, iv: {}, encryptedData={}, decryptedData={}", key, iv, encryptedData, new String(decryptedData, StandardCharsets.UTF_8));
                    // 解密成功则跳出循环
                    break;
                } catch (Exception ignored) {
                    // 如果解密失败，继续尝试下一分钟的密钥和IV
                    LoggerService.error("enc-log AES-DYN failed, decrypt key: {}, iv: {}, encryptedData={}, decryptedData={}", key, iv, encryptedData, decryptedData);
                    e = ignored;
                }
            }
            if (decryptedData != null) {
                return decryptedData;
            } else if (e == null) {
                throw new NullPointerException("AES解密失败, decryptedData is NULL, Exception is null");
            } else {
                throw new RuntimeException("AES解密失败.", e);
            }
        } catch (Exception e) {
            StackTraceElement[] stackTraceElements = null;
            if (e.getCause() != null && e.getCause().getStackTrace() != null) {
                stackTraceElements = e.getCause().getStackTrace();
            } else {
                stackTraceElements = e.getStackTrace();
            }
            int maxLinesToDisplay = 10;
            StringBuilder truncatedStackTraceString = new StringBuilder();
            if (stackTraceElements.length > maxLinesToDisplay) {
                StackTraceElement[] truncatedStackTrace = Arrays.copyOfRange(stackTraceElements, 0, maxLinesToDisplay);
                truncatedStackTraceString.append("...\n");
                for (StackTraceElement element : truncatedStackTrace) {
                    truncatedStackTraceString.append(element).append("\n");
                }
            } else {
                for (StackTraceElement element : stackTraceElements) {
                    truncatedStackTraceString.append(element).append("\n");
                }
            }
            String result = truncatedStackTraceString.toString();
            throw RPCExceptions.error(RPCErrorType.ErrorSSODecryptFailed, "cause: %s.. stack trace: %s", e.getCause().toString(), result);
        }
    }

    private static Seed getSeed(int decMin) {
        ZonedDateTime utcNow = ZonedDateTime.now(ZoneOffset.UTC);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedUtcTime = utcNow.format(formatter);
        long nowUTC0 = Time.getDateTime1(formattedUtcTime);
        int month = Time.month(nowUTC0);
        int day = Time.dayOfMonth(nowUTC0);
        int hour = Time.dayOfHour(nowUTC0);
        int minute = Time.minuteOfHour(nowUTC0) - decMin;
        int b1 = minute * 3 + month * 5;
        int b2 = hour * 5 + day * 4;
        Seed result = new Seed(b1, b2);
        LoggerService.debug("enc-log AESDynamicEncryption constant: month={}, day={}, hour={}, minute={}, b1={}, b2={}", month, day, hour, minute, result.a, result.b);
        return result;
    }

    private static class Seed {
        public final int a;
        public final int b;

        public Seed(int a, int b) {
            this.a = a;
            this.b = b;
        }
    }

    private static byte intToByte(int value) {
        return (byte) value;
    }

    private static byte[] xorByteArray(byte[] array1, byte b) {
        byte[] result = new byte[array1.length];
        for (int i = 0; i < array1.length; i++) {
            result[i] = (byte) (array1[i] ^ b);
        }
        return result;
    }

    public static void main(String[] args) {
        String byteString = "[-87, 51, 55, -37, -63, 13, 114, -41, -49, 99, 59, 54, -70, -15, -99, 63, 48, 126, 59, 73, 87, -125, -61, 55, -63, -88, -126, -128, 113, -100, -35, -56, -123, -29, -109, 83, -44, -48, 78, -117, -36, 89, -111, -102, 115, -50, -9, 121, -80, -44, 99, 89, 26, 119, 20, 103, -60, 14, 69, -66, -18, 62, -108, -55, -15, 99, 74, 64, -42, 23, 11, -42, -106, -61, 65, 87, 103, -37, -9, 24, 102, 93, -8, 109, -99, -123, 96, -105, -120, -57, 55, -7, 101, 71, 49, -63, 31, -40, -36, -112, -63, 75, -17, -98, 83, -117, -104, -40, 123, 85, 112, 127, 1, 122, 10, 112, 0, -35, -121, 112, -42, 94, -64, -32, -84, -54, -26, 106, 34, -100, 117, 115, 23, -39, -46, 93, 27, 113, 54, -76, 19, 10, 121, 118, -85, 47, -67, 118, 9, 82, -46, -28, 69, -66, -8, 104, 78, -77, -61, -106, -108, 104, -89, -123, 110, -70, -68, -60, -37, 95, -46, 18, 109, 42, 123, -21, -48, -4, -54, 11, -66, 72, 35, 97, 58, -1, -104, 123, -112, 13, -87, 118, 15, -2, 36, 65, -51, -85, -74, -88, -74, -96, 11, 25, -123, -24, 47, -116]";
        byte[] encryptedData = recoverByteArray(byteString);

        byte[] decryptedData = null;
        // 141046
        int month = 4;
        int day = 10;
        int hour = 14;
        int minute = 9;

        Seed seed = new Seed(minute * 3 + month * 5, hour * 5 + day * 4);

        byte[] key = xorByteArray(originalKeyBytes, intToByte(seed.a));
        byte[] iv = xorByteArray(originalIvBytes, intToByte(seed.b));
        try {
            Cipher cipher = Cipher.getInstance(MODE);
            cipher.init(Cipher.DECRYPT_MODE,
                    new SecretKeySpec(key, ALGORITHM),
                    new IvParameterSpec(iv));
            decryptedData = cipher.doFinal(encryptedData);
        } catch (Exception e) {

        }
        System.out.println(decryptedData);
    }

    /**
     * 将字符串转回byte[]
     *
     * @param inputString
     * @return
     */
    public static byte[] recoverByteArray(String inputString) {
        String[] byteStrings = inputString.replaceAll("[\\[\\]]", "").replaceAll(" ", "").split(",");
        List<Byte> byteList = new ArrayList<>();
        for (String byteString : byteStrings) {
            // 解析整数并转换为byte
            int intValue = Integer.parseInt(byteString);
            byte byteValue = (byte) intValue;
            byteList.add(byteValue);
        }
        // 将列表转换为byte数组
        byte[] recoveredBytes = new byte[byteList.size()];
        for (int i = 0; i < byteList.size(); i++) {
            recoveredBytes[i] = byteList.get(i);
        }
        return recoveredBytes;
    }
}
