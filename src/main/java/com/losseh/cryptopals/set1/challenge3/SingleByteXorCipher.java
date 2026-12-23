package com.losseh.cryptopals.set1.challenge3;

import com.losseh.cryptopals.set1.model.ScoredSingleKeyDecryptionResult;
import com.losseh.cryptopals.util.TextScorer;
import com.losseh.cryptopals.util.Xor;
import lombok.RequiredArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@RequiredArgsConstructor
public class SingleByteXorCipher {

    private static final HexFormat HEX = HexFormat.of();

    private final Xor xor;

    public String decrypt(String cipherText) {
        return decryptWithDetails(cipherText).decipheredText();
    }

    public ScoredSingleKeyDecryptionResult decryptWithDetails(String cipherText) {
        return decryptWithDetails(HEX.parseHex(cipherText));
    }

    public ScoredSingleKeyDecryptionResult decryptWithDetails(byte[] cipherTextBytes) {
        if (cipherTextBytes == null || cipherTextBytes.length == 0) {
            throw new IllegalArgumentException("cipher text must not be empty");
        }

        byte[] bestPlainText = null;
        byte bestKey = 0;
        int bestScore = Integer.MIN_VALUE;

        for (int i = 0; i < 256; i++) {
            byte key = (byte) i;
            byte[] candidate = xor.xorRepeating(cipherTextBytes, new byte[] {key});
            int score = TextScorer.score(candidate);
            if (score > bestScore) {
                bestScore = score;
                bestKey = key;
                bestPlainText = candidate.clone();
            }
        }

        return new ScoredSingleKeyDecryptionResult(
                bestKey,
                new String(bestPlainText, StandardCharsets.UTF_8),
                bestScore);
    }
}
