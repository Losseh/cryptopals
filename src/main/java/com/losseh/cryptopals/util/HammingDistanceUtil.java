package com.losseh.cryptopals.util;

import java.nio.charset.StandardCharsets;

public class HammingDistanceUtil {

    public int compute(String s1, String s2) {
        return compute(s1.getBytes(StandardCharsets.UTF_8), s2.getBytes(StandardCharsets.UTF_8));
    }

    public int compute(byte[] bytes1, byte[] bytes2) {
        if (bytes1 == null || bytes2 == null) {
            throw new IllegalArgumentException("inputs must not be null");
        }
        int length = bytes1.length;
        if (length != bytes2.length) {
            String message = String.format(
                    "bytes1.length != bytes2.length. bytes1.length = %d, bytes2.length = %d",
                    length, bytes2.length);
            throw new IllegalArgumentException(message);
        }

        int result = 0;
        for (int i = 0; i < length; i++) {
            result += Integer.bitCount((bytes1[i] ^ bytes2[i]) & 0xFF);
        }
        return result;
    }
}
