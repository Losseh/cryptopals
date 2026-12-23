package com.losseh.cryptopals.util;

import com.losseh.cryptopals.model.CbcEncryptionResult;
import lombok.RequiredArgsConstructor;

import java.security.SecureRandom;
import java.util.Arrays;

@RequiredArgsConstructor
public class CbcEncryptionUtil {

    private static final int BLOCK_SIZE = 16;

    private final EcbEncryptionUtil ecbEncryptionUtil;
    private final Pkcs7PaddingUtil pkcs7PaddingUtil;
    private final Xor xor;
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Encrypts with a fresh random initialization vector. Use {@link #encrypt(byte[], byte[], byte[])}
     * when a specific (deterministic) IV is required.
     */
    public CbcEncryptionResult encrypt(byte[] bytes, byte[] key) {
        return encrypt(bytes, key, generateInitVector());
    }

    public CbcEncryptionResult encrypt(byte[] bytes, byte[] key, byte[] initVector) {
        if (bytes == null) {
            throw new IllegalArgumentException("bytes must not be null");
        }
        validateInitVector(initVector);

        int resultBlocks = getResultBlocksCount(bytes);
        int resultSize = resultBlocks * BLOCK_SIZE;
        byte[] result = new byte[resultSize];
        byte[] paddedBytes = pkcs7PaddingUtil.pad(bytes, resultSize);
        byte[] previousBlock = initVector;
        for (int i = 0; i < resultBlocks; i++) {
            byte[] bytesSlice = Arrays.copyOfRange(paddedBytes, i * BLOCK_SIZE, (i + 1) * BLOCK_SIZE);
            byte[] blockCipherInput = xor.xor(previousBlock, bytesSlice);
            previousBlock = ecbEncryptionUtil.encrypt(blockCipherInput, key);
            System.arraycopy(previousBlock, 0, result, i * BLOCK_SIZE, BLOCK_SIZE);
        }

        return new CbcEncryptionResult(result, initVector.clone());
    }

    public byte[] decrypt(byte[] bytes, byte[] key, byte[] initVector) {
        if (bytes == null || bytes.length == 0 || bytes.length % BLOCK_SIZE != 0) {
            throw new IllegalArgumentException(
                    "ciphertext length must be a positive multiple of " + BLOCK_SIZE
                            + ", was " + (bytes == null ? "null" : bytes.length));
        }
        validateInitVector(initVector);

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

    private void validateInitVector(byte[] initVector) {
        if (initVector == null || initVector.length != BLOCK_SIZE) {
            throw new IllegalArgumentException(
                    "init vector must be exactly " + BLOCK_SIZE + " bytes, was "
                            + (initVector == null ? "null" : initVector.length));
        }
    }

    private byte[] generateInitVector() {
        byte[] initVector = new byte[BLOCK_SIZE];
        secureRandom.nextBytes(initVector);
        return initVector;
    }
}
