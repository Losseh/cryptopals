package com.losseh.cryptopals.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class Pkcs7PaddingUtilTest {

    private final HexFormat HEX = HexFormat.of();

    private final Pkcs7PaddingUtil testee = new Pkcs7PaddingUtil();

    @Test
    void shouldPad() {
        byte[] input = "YELLOW SUBMARINE".getBytes(StandardCharsets.UTF_8);

        byte[] actual = testee.pad(input, 20);

        String expected = HEX.formatHex(input) + "04".repeat(4);
        assertThat(HEX.formatHex(actual)).isEqualTo(expected);
    }

    @ParameterizedTest
    @MethodSource("removePaddingTestData")
    void shouldRemovePadding(String inputHexBytes, String expectedHexBytes) {
        byte[] actual = testee.removePadding(HEX.parseHex(inputHexBytes));

        assertThat(HEX.formatHex(actual)).isEqualTo(expectedHexBytes);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            // empty input
            "",
            // not block-aligned
            "000000000000000000000000000000",
            // padding length 0
            "00000000000000000000000000000000",
            // padding length 17 (> block size)
            "00000000000000000000000000000011",
            // last byte 0xFF, which would be negative if not masked
            "000000000000000000000000000000ff",
            // padding length 11 but one padding byte is 0x0c
            "909192930c0c0c0c0c0c0c0c0c0c0b",
            // padding length 16 but one padding byte is 0x0f
            "9091929390919293909192939091920e"
    })
    void shouldRejectInvalidPadding(String inputHexBytes) {
        byte[] input = HEX.parseHex(inputHexBytes);

        assertThatThrownBy(() -> testee.removePadding(input))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectPaddingLongerThanSingleByte() {
        assertThatThrownBy(() -> testee.pad(new byte[0], 200))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectInputLongerThanTargetLength() {
        assertThatThrownBy(() -> testee.pad(new byte[10], 5))
                .isInstanceOf(IllegalStateException.class);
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
