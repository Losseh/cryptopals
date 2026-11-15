package com.losseh.cryptopals.util;

import com.losseh.cryptopals.model.CbcEncryptionResult;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@RequiredArgsConstructor
public class CbcEncryptionUtil {

    private static final int BLOCK_SIZE = 16;

    private final EcbEncryptionUtil ecbEncryptionUtil;
    private final Pkcs7PaddingUtil pkcs7PaddingUtil;
    private final Xor xor;

    public CbcEncryptionResult encrypt(byte[] bytes, byte[] key) {
        int resultBlocks = getResultBlocksCount(bytes);
        int resultSize = resultBlocks * BLOCK_SIZE;
        byte[] result = new byte[resultSize];
        byte[] paddedBytes = pkcs7PaddingUtil.pad(bytes, resultSize);
        byte[] initVector = getInitVector();
        byte[] previousBlock = initVector;
        for (int i = 0; i < resultBlocks; i++) {
            byte[] bytesSlice = Arrays.copyOfRange(paddedBytes, i * BLOCK_SIZE, (i + 1) * BLOCK_SIZE);
            byte[] blockCipherInput = xor.xor(previousBlock, bytesSlice);
            previousBlock = ecbEncryptionUtil.encrypt(blockCipherInput, key);
            System.arraycopy(previousBlock, 0, result, i * BLOCK_SIZE, BLOCK_SIZE);
        }

        return new CbcEncryptionResult(result, initVector);
    }

    public byte[] decrypt(byte[] bytes, byte[] key, byte[] initVector) {
        if (bytes.length % BLOCK_SIZE > 0) {
            throw new IllegalStateException("bytes.length is not a multiple of " + BLOCK_SIZE);
        }

        int resultBlocks = bytes.length / BLOCK_SIZE;
        byte[] result = new byte[bytes.length];
        byte[] previousBlock = initVector;
        for (int i = 0; i < resultBlocks; i++) {
            byte[] bytesSlice = Arrays.copyOfRange(bytes, i * BLOCK_SIZE, (i + 1) * BLOCK_SIZE);
            byte[] decryptedBytesSlice = ecbEncryptionUtil.decrypt(bytesSlice, key);
            byte[] plaintextSlice = xor.xor(previousBlock, decryptedBytesSlice);
            System.arraycopy(plaintextSlice, 0, result, i * BLOCK_SIZE, BLOCK_SIZE);
            previousBlock = bytesSlice;
        }

        return pkcs7PaddingUtil.removePadding(result);
    }

    private int getResultBlocksCount(byte[] bytes) {
        return (bytes.length + BLOCK_SIZE) / BLOCK_SIZE;
    }

    private byte[] getInitVector() {
        byte[] result = new byte[BLOCK_SIZE];
        Arrays.fill(result, (byte) 0x03);
        return result;
    }
}
