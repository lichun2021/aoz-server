package com.camelgames.doomsdayserver.sso.service.crypto;

public interface Crypto {
    byte[] encrypt(byte[] data);
    byte[] decrypt(byte[] encryptedData);
}
