/*
 *   @(#)file      		MD5.java
 *   @(#)author    		elvis.yi
 *   @(#)version   		1.0
 *   @(#)date      		09/05/04
 *	@(#)description		md5 tool  ;
 *
 */

package com.camelgames.tools;

import java.nio.ByteBuffer;
import java.security.MessageDigest;

public class MD5 {
    private static final char[] HEX_DIGITS = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f' };

    static public String Encoder(String str) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            md5.update(str.getBytes());
            final byte[] digest = md5.digest();

            return getFormattedText(digest);
        } catch (Exception e) {

        }
        return null;
    }

    static public String Encoder(ByteBuffer buffer) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            md5.update(buffer);
            final byte[] digest = md5.digest();
            return getFormattedText(digest);
        } catch (Exception e) {

        }
        return null;

    }

    /**
     * Takes the raw bytes from the digest and formats them correct.
     * 
     * @param bytes
     *            the raw bytes from the digest.
     * @return the formatted bytes.
     */
    private static String getFormattedText(byte[] bytes) {
        final StringBuilder buf = new StringBuilder(bytes.length * 2);

        for (int j = 0; j < bytes.length; j++) {
            buf.append(HEX_DIGITS[(bytes[j] >> 4) & 0x0f]);
            buf.append(HEX_DIGITS[bytes[j] & 0x0f]);
        }
        return buf.toString();
    }

}
