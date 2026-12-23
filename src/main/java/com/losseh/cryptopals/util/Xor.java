package com.losseh.cryptopals.util;

import java.util.HexFormat;

public class Xor {

    public String xor(String text, String key) {
        byte[] textBytes = HexFormat.of().parseHex(text);
        byte[] keyBytes = HexFormat.of().parseHex(key);
        byte[] resultBytes = xor(textBytes, keyBytes);
        return HexFormat.of().formatHex(resultBytes);
    }

    public byte[] xorRepeating(byte[] textBytes, byte[] keyBytes) {
        if (textBytes == null || keyBytes == null) {
            throw new IllegalArgumentException("text and key must not be null");
        }
        if (keyBytes.length == 0) {
            throw new IllegalArgumentException("key must not be empty");
        }
        byte[] result = new byte[textBytes.length];
        for (int i = 0; i < textBytes.length; i++) {
            result[i] = (byte) (textBytes[i] ^ keyBytes[i % keyBytes.length]);
        }
        return result;
    }

    public byte[] xor(byte[] bytes1, byte[] bytes2) {
        if (bytes1 == null || bytes2 == null) {
            throw new IllegalArgumentException("inputs must not be null");
        }
        int size1 = bytes1.length;
        int size2 = bytes2.length;
        if (size1 != size2) {
            throw new IllegalArgumentException(String.format("bytes1.length(%d) != bytes2.length(%d)", size1, size2));
        }
        byte[] result = new byte[size1];
        for (int i = 0; i < size1; i++) {
            result[i] = (byte) (bytes1[i] ^ bytes2[i]);
        }
        return result;
    }
}
