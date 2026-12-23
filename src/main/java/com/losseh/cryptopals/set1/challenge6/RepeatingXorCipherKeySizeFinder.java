package com.losseh.cryptopals.set1.challenge6;

import com.losseh.cryptopals.util.Base64FileReader;
import com.losseh.cryptopals.util.HammingDistanceUtil;
import lombok.RequiredArgsConstructor;
import one.util.streamex.EntryStream;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@RequiredArgsConstructor
public class RepeatingXorCipherKeySizeFinder {

    private static final int MIN_KEY_SIZE = 2;
    private static final int MAX_KEY_SIZE = 40;

    private final HammingDistanceUtil hammingDistanceUtil;
    private final Base64FileReader base64FileReader;

    public int findKeySize(Path file) {
        List<Integer> candidates = findKeySizeCandidates(file, 1);
        if (candidates.isEmpty()) {
            throw new IllegalArgumentException("ciphertext is too short to determine a repeating XOR key size");
        }
        return candidates.get(0);
    }

    /**
     * Returns up to {@code limit} key sizes with the smallest normalized Hamming distance,
     * best candidate first. Key sizes that do not fit at least two blocks of the input are skipped.
     */
    public List<Integer> findKeySizeCandidates(Path file, int limit) {
        if (limit < 1) {
            throw new IllegalArgumentException("limit must be positive, was " + limit);
        }
        byte[] bytes = base64FileReader.readAndDecode(file);

        Map<Integer, Float> normEditDistanceByKeySize = new TreeMap<>();
        for (int keySize = MIN_KEY_SIZE; keySize <= MAX_KEY_SIZE; keySize++) {
            if (bytes.length / keySize < 2) {
                continue;
            }
            float distance = computeNormalizedHammingDistance(bytes, keySize);
            normEditDistanceByKeySize.put(keySize, distance);
        }

        return EntryStream.of(normEditDistanceByKeySize)
                .sortedBy(Map.Entry::getValue)
                .keys()
                .limit(limit)
                .toList();
    }

    private float computeNormalizedHammingDistance(byte[] bytes, int keySize) {
        int pairs = bytes.length / keySize / 2;
        int accumulator = 0;
        for (int i = 0; i < pairs; i++) {
            int offset = i * 2 * keySize;
            byte[] bytes1 = Arrays.copyOfRange(bytes, offset, offset + keySize);
            byte[] bytes2 = Arrays.copyOfRange(bytes, offset + keySize, offset + 2 * keySize);
            accumulator += hammingDistanceUtil.compute(bytes1, bytes2);
        }
        return (float) accumulator / pairs / keySize;
    }
}
