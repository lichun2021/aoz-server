package com.camelgames.tools;

import java.io.UnsupportedEncodingException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

public abstract class RequestCipher {

    /**
     * 加密
     * 
     * @param content
     *            需要加密的内容
     * @param password
     *            加密密码
     * @return
     * @throws BadPaddingException
     * @throws IllegalBlockSizeException
     * @throws NoSuchPaddingException
     * @throws NoSuchAlgorithmException
     * @throws UnsupportedEncodingException
     * @throws InvalidKeyException
     */
    abstract public byte[] encrypt(String content, long secretKey) throws Exception;

    /**
     * 解密
     * 
     * @param content
     *            待解密内容
     * @param password
     *            解密密钥
     * @return
     * @throws InvalidKeyException
     * @throws NoSuchPaddingException
     * @throws NoSuchAlgorithmException
     * @throws BadPaddingException
     * @throws IllegalBlockSizeException
     */
    abstract public byte[] decrypt(byte[] content, long secretKey) throws Exception;

    public byte[] generateSecretKey(long seed) {
        byte[] ret = new byte[16];
        ret[0] = (byte) (seed & 0x00000000000000ffl);
        ret[1] = (byte) ((seed & 0x000000000000ff00l) >> 8);
        ret[2] = (byte) ((seed & 0x0000000000ff0000l) >> 16);
        ret[3] = (byte) ((seed & 0x00000000ff000000l) >> 24);
        ret[4] = (byte) ((seed & 0x000000ff00000000l) >> 32);
        ret[5] = (byte) ((seed & 0x0000ff0000000000l) >> 40);
        ret[6] = (byte) ((seed & 0x00ff000000000000l) >> 48);
        ret[7] = (byte) (seed >> 56);
        ret[8] = (byte) (seed >> 56);
        ret[9] = (byte) ((seed & 0x00ff000000000000l) >> 48);
        ret[10] = (byte) ((seed & 0x0000ff0000000000l) >> 40);
        ret[11] = (byte) ((seed & 0x000000ff00000000l) >> 32);
        ret[12] = (byte) ((seed & 0x00000000ff000000l) >> 24);
        ret[13] = (byte) ((seed & 0x0000000000ff0000l) >> 16);
        ret[14] = (byte) ((seed & 0x000000000000ff00l) >> 8);
        ret[15] = (byte) (seed & 0x00000000000000ffl);
        return ret;
    }

    public RequestCipher() {
        super();
    }

}