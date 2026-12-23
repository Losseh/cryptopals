package com.losseh.cryptopals.set1.challenge4;

import com.losseh.cryptopals.set1.model.ScoredSingleKeyDecryptionResult;
import com.losseh.cryptopals.set1.challenge3.SingleByteXorCipher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import one.util.streamex.StreamEx;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

@Slf4j
@RequiredArgsConstructor
public class SingleByteXorCipherFinder {

    private final SingleByteXorCipher singleByteXorCipher;

    public String findAndDecipher(Path file) throws IOException {
        try (var lines = Files.lines(file)) {
            return StreamEx.of(lines)
                    .map(singleByteXorCipher::decryptWithDetails)
                    .max(Comparator.comparingInt(ScoredSingleKeyDecryptionResult::score))
                    .map(result -> {
                        log.info("winner score = {}, key = {}, deciphered = {}",
                                result.score(), result.key(), result.decipheredText());
                        return result.decipheredText();
                    })
                    .orElseThrow(() -> new IllegalArgumentException("file is empty: " + file));
        }
    }
}
