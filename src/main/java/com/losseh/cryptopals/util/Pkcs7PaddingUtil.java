package com.losseh.cryptopals.util;

import java.util.Arrays;

public class Pkcs7PaddingUtil {

    private static final int BLOCK_SIZE = 16;

    public byte[] pad(byte[] bytes, int length) {
        if (bytes.length > length) {
            String message = String.format("bytes.length=%d > length=%d", bytes.length, length);
            throw new IllegalStateException(message);
        }
        int padCount = length - bytes.length;
        if (padCount > Byte.MAX_VALUE) {
            throw new IllegalArgumentException("PKCS#7 padding length must fit in a single byte: " + padCount);
        }

        byte[] result = new byte[length];
        System.arraycopy(bytes, 0, result, 0, bytes.length);
        Arrays.fill(result, bytes.length, length, (byte) padCount);

        return result;
    }

    public byte[] removePadding(byte[] bytes) {
        if (bytes == null) {
            throw new IllegalArgumentException("bytes must not be null");
        }
        if (bytes.length == 0 || bytes.length % BLOCK_SIZE != 0) {
            throw new IllegalArgumentException(
                    "expected non-empty AES block-aligned input, length=" + bytes.length);
        }

        int paddingBytesCount = bytes[bytes.length - 1] & 0xFF;
        validatePadding(bytes, paddingBytesCount);
        return Arrays.copyOfRange(bytes, 0, bytes.length - paddingBytesCount);
    }

    private void validatePadding(byte[] bytes, int paddingBytesCount) {
        if (paddingBytesCount < 1 || paddingBytesCount > BLOCK_SIZE) {
            throw new IllegalArgumentException(
                    "invalid PKCS#7 padding length: " + paddingBytesCount);
        }

        int mismatches = 0;
        for (int i = bytes.length - paddingBytesCount; i < bytes.length; i++) {
            mismatches |= (bytes[i] & 0xFF) ^ paddingBytesCount;
        }
        if (mismatches != 0) {
            throw new IllegalArgumentException("invalid PKCS#7 padding bytes");
        }
    }
}
