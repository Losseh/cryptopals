package com.losseh.cryptopals.util;

import java.util.Arrays;

public class Pkcs7PaddingUtil {

    public byte[] pad(byte[] bytes, int length) {
        if (bytes.length > length) {
            String message = String.format("bytes.length=%d > length=%d", bytes.length, length);
            throw new IllegalStateException(message);
        }

        byte[] result = new byte[length];
        System.arraycopy(bytes, 0, result, 0, bytes.length);

        byte padByte = (byte) (length - bytes.length);
        Arrays.fill(result, bytes.length, length, padByte);

        return result;
    }

    public byte[] removePadding(byte[] bytes) {
        int paddingBytesCount = bytes[bytes.length - 1];
        validatePadding(bytes, paddingBytesCount);
        return Arrays.copyOfRange(bytes, 0, bytes.length - paddingBytesCount);
    }

    private void validatePadding(byte[] bytes, int paddingBytesCount) {
        for (int i = bytes.length - paddingBytesCount; i < bytes.length; i++) {
            byte paddingByte = bytes[i];
            if (paddingByte != paddingBytesCount) {
                String message = String.format("invalid padding byte=%d, expected=%d", paddingByte, paddingBytesCount);
                throw new IllegalStateException(message);
            }
        }
    }
}
