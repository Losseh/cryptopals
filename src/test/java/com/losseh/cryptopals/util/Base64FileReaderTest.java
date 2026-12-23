package com.losseh.cryptopals.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class Base64FileReaderTest {

    private final Base64FileReader testee = new Base64FileReader(new FileReader());

    @Test
    void shouldReadAndDecodeBase64(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("encoded.txt");
        String plainText = "hello world";
        Files.writeString(file,
                Base64.getEncoder().encodeToString(plainText.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);

        byte[] actual = testee.readAndDecode(file);

        assertThat(new String(actual, StandardCharsets.UTF_8)).isEqualTo(plainText);
    }

    @Test
    void shouldDecodeBase64SplitAcrossLines(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("multiline.txt");
        Files.writeString(file, "aGVs\nbG8=", StandardCharsets.UTF_8);

        byte[] actual = testee.readAndDecode(file);

        assertThat(new String(actual, StandardCharsets.UTF_8)).isEqualTo("hello");
    }

    @Test
    void shouldIncludeFilePathInDecodingError(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("invalid.txt");
        Files.writeString(file, "not valid base64 !!!", StandardCharsets.UTF_8);

        assertThatThrownBy(() -> testee.readAndDecode(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(file.toString());
    }

    @Test
    void shouldIncludeFilePathInReadError(@TempDir Path tempDir) {
        Path file = tempDir.resolve("missing.txt");

        assertThatThrownBy(() -> testee.readAndDecode(file))
                .hasMessageContaining(file.toString());
    }
}
