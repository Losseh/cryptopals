package com.losseh.cryptopals.set1.challenge6;

import com.losseh.cryptopals.set1.model.DecryptionResult;
import com.losseh.cryptopals.set1.challenge3.SingleByteXorCipher;
import com.losseh.cryptopals.util.Base64FileReader;
import com.losseh.cryptopals.util.TextScorer;
import com.losseh.cryptopals.util.Xor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class RepeatingXorCipherDecryptor {

    private static final int CANDIDATE_COUNT = 5;

    private final Base64FileReader base64FileReader;
    private final SingleByteXorCipher singleByteXorCipher;
    private final Xor xor;
    private final RepeatingXorCipherKeySizeFinder keySizeFinder;

    /**
     * Detects the key size automatically, trying several top candidates and keeping the
     * decryption that scores best as English plaintext.
     */
    public DecryptionResult decrypt(Path file) {
        List<Integer> candidates = keySizeFinder.findKeySizeCandidates(file, CANDIDATE_COUNT);
        if (candidates.isEmpty()) {
            throw new IllegalArgumentException("ciphertext is too short to determine a repeating XOR key size");
        }

        DecryptionResult bestResult = null;
        int bestScore = Integer.MIN_VALUE;
        for (int keySize : candidates) {
            DecryptionResult candidate = decrypt(file, keySize);
            int score = TextScorer.score(candidate.decryptedText().getBytes(StandardCharsets.UTF_8));
            log.debug("keySize={}, score={}", keySize, score);
            if (score > bestScore) {
                bestScore = score;
                bestResult = candidate;
            }
        }
        return bestResult;
    }

    public DecryptionResult decrypt(Path file, int keySize) {
        if (keySize < 1) {
            throw new IllegalArgumentException("keySize must be positive, was " + keySize);
        }
        byte[] allBytes = base64FileReader.readAndDecode(file);
        if (keySize > allBytes.length) {
            throw new IllegalArgumentException(
                    "keySize " + keySize + " exceeds ciphertext length " + allBytes.length);
        }

        byte[] key = new byte[keySize];
        for (int keyOffset = 0; keyOffset < keySize; keyOffset++) {
            byte[] keyOffsetBytes = getBytes(allBytes, keySize, keyOffset);
            key[keyOffset] = singleByteXorCipher.decryptWithDetails(keyOffsetBytes).key();
        }

        log.info("key={}", HexFormat.of().formatHex(key));

        byte[] decryptedBytes = xor.xorRepeating(allBytes, key);
        return new DecryptionResult(key, new String(decryptedBytes, StandardCharsets.UTF_8));
    }

    private byte[] getBytes(byte[] bytes, int keySize, int keyOffset) {
        int size = (bytes.length - keyOffset + keySize - 1) / keySize;
        if (keyOffset >= bytes.length) {
            return new byte[0];
        }
        byte[] result = new byte[size];
        for (int i = 0; i < size; i++) {
            int keyIndex = i * keySize + keyOffset;
            result[i] = bytes[keyIndex];
        }
        return result;
    }
}
