package com.losseh.cryptopals.set1.challenge8;

import com.losseh.cryptopals.util.FileReader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class EcbDetectionUtilTest {

    private final EcbDetectionUtil testee = new EcbDetectionUtil(
            new FileReader()
    );

    @Test
    void shouldGetEcbLineIndexes() {
        Path file = Path.of("src", "test", "resources", "challenge8", "8.txt");

        Set<Integer> actual = testee.getEcbLineIndexes(file);

        assertThat(actual).isEqualTo(Set.of(132));
    }

    @Test
    void shouldSkipMalformedLinesInsteadOfFailing(@TempDir Path tempDir) throws IOException {
        String repeatedBlockLine = "00".repeat(16) + "11".repeat(16) + "00".repeat(16);
        String nonHexLine = "zz".repeat(32);
        Path file = tempDir.resolve("mixed.txt");
        Files.writeString(file, String.join("\n", List.of(
                "abc",
                repeatedBlockLine,
                nonHexLine,
                "aa".repeat(16) + "bb".repeat(16)
        )), StandardCharsets.UTF_8);

        Set<Integer> actual = testee.getEcbLineIndexes(file);

        assertThat(actual).isEqualTo(Set.of(1));
    }
}
