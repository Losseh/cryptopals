package com.losseh.cryptopals.set2.challenge10;

import com.losseh.cryptopals.util.Base64FileReader;
import com.losseh.cryptopals.util.CbcEncryptionUtil;
import lombok.RequiredArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

@RequiredArgsConstructor
public class CbcEncryptionChallenge10Decryptor {

    private final CbcEncryptionUtil cbcEncryptionUtil;
    private final Base64FileReader base64FileReader;

    public String decrypt(Path file, byte[] key, byte[] initVector) {
        byte[] bytes = base64FileReader.readAndDecode(file);
        byte[] decrypted = cbcEncryptionUtil.decrypt(bytes, key, initVector);
        return new String(decrypted, StandardCharsets.UTF_8);
    }
}
