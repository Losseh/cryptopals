package com.losseh.cryptopals.util;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class TextScorerTest {

    @Test
    void shouldPreferEnglishTextOverGibberish() {
        int english = TextScorer.score("Now that the party is jumping\n".getBytes(StandardCharsets.UTF_8));
        int binary = TextScorer.score(new byte[]{0x00, 0x01, (byte) 0xFF, (byte) 0x80, 0x02});

        assertThat(english).isGreaterThan(binary);
    }
}
