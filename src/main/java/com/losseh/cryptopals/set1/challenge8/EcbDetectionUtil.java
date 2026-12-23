package com.losseh.cryptopals.set1.challenge8;

import com.losseh.cryptopals.util.FileReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@RequiredArgsConstructor
public class EcbDetectionUtil {

    private static final int BLOCK_SIZE = 16;
    private static final int BLOCK_HEX_DIGITS = 2 * BLOCK_SIZE;
    private static final HexFormat HEX = HexFormat.of();

    private final FileReader fileReader;

    public Set<Integer> getEcbLineIndexes(Path file) {
        List<String> lines = fileReader.readLines(file);
        Set<Integer> indexes = new LinkedHashSet<>();
        for (int index = 0; index < lines.size(); index++) {
            if (isEcb(lines.get(index), index)) {
                indexes.add(index);
            }
        }
        log.info("found ECB ciphertext indexes: {}", indexes);
        return indexes;
    }

    private boolean isEcb(String cipherText, int lineIndex) {
        if (cipherText.length() % BLOCK_HEX_DIGITS != 0) {
            log.warn("skipping line {}: length {} is not a multiple of {} hex characters",
                    lineIndex, cipherText.length(), BLOCK_HEX_DIGITS);
            return false;
        }

        byte[] cipherBytes;
        try {
            cipherBytes = HEX.parseHex(cipherText);
        } catch (IllegalArgumentException e) {
            log.warn("skipping line {}: not valid hex ({})", lineIndex, e.getMessage());
            return false;
        }

        Map<ByteBuffer, Integer> blockFrequency = new HashMap<>();
        for (int offset = 0; offset < cipherBytes.length; offset += BLOCK_SIZE) {
            ByteBuffer block = ByteBuffer.wrap(cipherBytes, offset, BLOCK_SIZE).slice();
            if (blockFrequency.merge(block, 1, Integer::sum) > 1) {
                return true;
            }
        }
        return false;
    }
}
