package com.losseh.cryptopals.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HexFormat;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Pkcs7PaddingUtilTest {

    private final HexFormat HEX = HexFormat.of();

    private final Pkcs7PaddingUtil testee = new Pkcs7PaddingUtil();

    @Test
    void shouldPad() {
        String input = "YELLOW SUBMARINE";

        byte[] actual = testee.pad(input.getBytes(), 20);

        String expected = HEX.formatHex(input.getBytes()) + "04".repeat(4);
        assertThat(HEX.formatHex(actual)).isEqualTo(expected);
    }

    @ParameterizedTest
    @MethodSource("removePaddingTestData")
    void shouldRemovePadding(String inputHexBytes, String expectedHexBytes) {
        byte[] actual = testee.removePadding(HEX.parseHex(inputHexBytes));

        assertThat(HEX.formatHex(actual)).isEqualTo(expectedHexBytes);
    }

    private static Stream<Arguments> removePaddingTestData() {
        return Stream.of(
                Arguments.of(
                        "909192930c0c0c0c0c0c0c0c0c0c0c0c",
                        "90919293"
                ),
                Arguments.of(
                        "9091929390919293909192939091929310101010101010101010101010101010",
                        "90919293909192939091929390919293"
                )
        );
    }
}