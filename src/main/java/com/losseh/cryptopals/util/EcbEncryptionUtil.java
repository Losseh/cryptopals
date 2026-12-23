package com.losseh.cryptopals.util;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;

public class EcbEncryptionUtil {

    private static final String CIPHER_CONFIG_NO_PADDING = "AES/ECB/NoPadding";

    public byte[] encrypt(byte[] bytes, byte[] keyBytes) {
        try {
            return createCipher(Cipher.ENCRYPT_MODE, keyBytes).doFinal(bytes);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("AES-ECB encryption failed", e);
        }
    }

    public byte[] decrypt(byte[] bytes, byte[] keyBytes) {
        try {
            return createCipher(Cipher.DECRYPT_MODE, keyBytes).doFinal(bytes);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("AES-ECB decryption failed", e);
        }
    }

    private Cipher createCipher(int mode, byte[] keyBytes) throws GeneralSecurityException {
        if (keyBytes == null || (keyBytes.length != 16 && keyBytes.length != 24 && keyBytes.length != 32)) {
            throw new IllegalArgumentException(
                    "AES key must be 16, 24 or 32 bytes, was "
                            + (keyBytes == null ? "null" : keyBytes.length));
        }
        Cipher cipher = Cipher.getInstance(CIPHER_CONFIG_NO_PADDING);
        cipher.init(mode, new SecretKeySpec(keyBytes, "AES"));
        return cipher;
    }
}
