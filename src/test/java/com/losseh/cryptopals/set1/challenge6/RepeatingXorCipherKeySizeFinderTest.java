package com.losseh.cryptopals.set1.challenge6;

import com.losseh.cryptopals.util.Base64FileReader;
import com.losseh.cryptopals.util.FileReader;
import com.losseh.cryptopals.util.HammingDistanceUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RepeatingXorCipherKeySizeFinderTest {

    private static final Path FILE = Path.of("src", "test", "resources", "challenge6", "6.txt");

    private final RepeatingXorCipherKeySizeFinder testee = new RepeatingXorCipherKeySizeFinder(
            new HammingDistanceUtil(),
            new Base64FileReader(
                    new FileReader()
            )
    );

    //set1/challenge6
    @Test
    void shouldFindKeySize() {
        int actual = testee.findKeySize(FILE);

        assertThat(actual).isEqualTo(29);
    }

    @Test
    void shouldReturnKeySizeCandidatesBestFirst() {
        List<Integer> actual = testee.findKeySizeCandidates(FILE, 5);

        assertThat(actual).hasSize(5);
        assertThat(actual.get(0)).isEqualTo(29);
        assertThat(actual).doesNotHaveDuplicates();
    }

    @Test
    void shouldRejectTooShortCiphertext(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("short.txt");
        String shortBase64 = Base64.getEncoder().encodeToString("x".getBytes(StandardCharsets.UTF_8));
        Files.writeString(file, shortBase64, StandardCharsets.UTF_8);

        assertThat(testee.findKeySizeCandidates(file, 5)).isEmpty();
        assertThatThrownBy(() -> testee.findKeySize(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("too short");
    }

    @Test
    void shouldRejectNonPositiveLimit() {
        assertThatThrownBy(() -> testee.findKeySizeCandidates(FILE, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
