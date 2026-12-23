package com.losseh.cryptopals.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FileReaderTest {

    private final FileReader testee = new FileReader();

    @Test
    void shouldReadLinesWithoutSeparators(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("lines.txt");
        Files.writeString(file, "abc\ndef\nghi", StandardCharsets.UTF_8);

        assertThat(testee.read(file)).isEqualTo("abcdefghi");
        assertThat(testee.readLines(file)).isEqualTo(List.of("abc", "def", "ghi"));
    }
}
