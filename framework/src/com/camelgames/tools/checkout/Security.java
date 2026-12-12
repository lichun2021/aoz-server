// Copyright 2010 Google Inc. All Rights Reserved.

package com.camelgames.tools.checkout;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;

// Slim version. Does not check nouns

/**
 * Security-related methods. For a secure implementation, all of this code should be implemented on a server that communicates with the application on the device. For the sake of simplicity and
 * clarity of this example, this code is included here and is executed on the device. If you must verify the purchases on the phone, you should obfuscate this code to make it harder for an attacker to
 * replace the code with stubs that treat all purchases as verified.
 */
public class Security {

    private static final String KEY_FACTORY_ALGORITHM = "RSA";
    private static final String SIGNATURE_ALGORITHM = "SHA1withRSA";

    /**
     * Generates a PublicKey instance from a string containing the Base64-encoded public key.
     * 
     * @param encodedPublicKey
     *            Base64-encoded public key
     * @throws IllegalArgumentException
     *             if encodedPublicKey is invalid
     */
    public static PublicKey generatePublicKey(String encodedPublicKey) {
        try {
            byte[] decodedKey = Base64.decode(encodedPublicKey);
            KeyFactory keyFactory = KeyFactory.getInstance(KEY_FACTORY_ALGORITHM);
            return keyFactory.generatePublic(new X509EncodedKeySpec(decodedKey));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verifies that the signature from the server matches the computed signature on the data. Returns true if the data is correctly signed.
     * 
     * @param publicKey
     *            public key associated with the developer account
     * @param signedData
     *            signed data from server
     * @param signature
     *            server signature
     * @return true if the data and signature match
     */
    public static boolean verify(PublicKey publicKey, String signedData, String signature) {

        Signature sig;
        try {
            sig = Signature.getInstance(SIGNATURE_ALGORITHM);
            sig.initVerify(publicKey);
            sig.update(signedData.getBytes());
            if (!sig.verify(Base64.decode(signature))) {
                return false;
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void main(String[] argv) {
        PublicKey key = Security
                .generatePublicKey("MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAm2DECSDmueM0HH8zKE6U3N/dT3VjT2VYv8rstObSfjCeNZFH0kOkzN1puwN8ThhxC+TjPbShjTHsZjZXUsWlqEg59bogb5OhjmsI21JDiuSg5t5IVMGP35aAuIKfsbET/W6TTFAxA7E71xMHaFAl8b754ouyktbjedwT/TltShg6GMHW1aY17FBGFmTOL/lM5qQ4ePRCn3N+rErrqBsgCrcMC4sGa6hOKx4urQFcqWKcNl007ImeCBR/LFLLP7PMVJls6iEeZf9GhW4o988XAlFdWj6oly/RwjzoWZ2as5nhNa+7jgirxfdvb4xtHoVfFxUp8GsmXSCXhDxGJ3PvrwIDAQAB");
        Security.verify(
                key,
                "{\"nonce\":20,\"orders\":[{\"notificationId\":\"-9148812214463737934\",\"orderId\":\"671527722691293\",\"packageName\":\"com.camelgames.googlecheckout\",\"productId\":\"pack3\",\"purchaseTime\":1323821289000,\"purchaseState\":1},{\"notificationId\":\"236692100509686600\",\"orderId\":\"108311870348125\",\"packageName\":\"com.camelgames.googlecheckout\",\"productId\":\"pack3\",\"purchaseTime\":1323832376000,\"purchaseState\":0},{\"notificationId\":\"2084437165431693155\",\"orderId\":\"242756675915560\",\"packageName\":\"com.camelgames.googlecheckout\",\"productId\":\"pack3\",\"purchaseTime\":1323854919000,\"purchaseState\":0}]},",
                "iL+wOMLYT58PtTV9XeUB87bN4hvHywxKkBJGcV+bVsI5y268u+ZZC0ARQrdtVGLHH4FZhIYdv+UPtrHqa6PhyJomfUv9B8wet9qoTljiAtV4svyzB0ToFHienyWS2w3GMhLYZl0jc0SmV13nTACGyjXk630+9RjIVaEWW+W8Pfhkk7RQR5c9fmJy4qnQQWT5vtv5DK+Bd0QHeYahyXz0ZdLAjqH/MvIKsU2ZjDlBHuXQ4C/JeEynBes2OJ5bQCok463hFEDiJvkVOQYWDrbS9GYIzMfer6xlmSyA9jv561DVMwJMk+7GdRkv9D/BhbDlImWhqDBNWfg6PFoeU4hqoQ==");
    }
}
