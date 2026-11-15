package com.losseh.cryptopals.model;

public record CbcEncryptionResult(byte[] encryptedBytes, byte[] initVector) {
}
