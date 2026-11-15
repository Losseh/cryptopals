package com.losseh.cryptopals.util;

import com.losseh.cryptopals.model.CbcEncryptionResult;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HexFormat;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class CbcEncryptionUtilTest {

    private static final HexFormat HEX = HexFormat.of();
    private static final String KEY = "abcdEFGH12345678";

    private final CbcEncryptionUtil testee = new CbcEncryptionUtil(
            new EcbEncryptionUtil(),
            new Pkcs7PaddingUtil(),
            new Xor()
    );

    @ParameterizedTest
    @MethodSource("encryptTestData")
    void shouldEncrypt(String input, String expectedHex) {
        CbcEncryptionResult actual = testee.encrypt(input.getBytes(), KEY.getBytes());

        assertThat(HEX.formatHex(actual.encryptedBytes())).isEqualTo(expectedHex);
    }

    @ParameterizedTest
    @MethodSource("roundTripTestData")
    void shouldEncryptAndDecrypt(String input) {
        CbcEncryptionResult encrypted = testee.encrypt(input.getBytes(), KEY.getBytes());
        byte[] decrypted = testee.decrypt(encrypted.encryptedBytes(), KEY.getBytes(), encrypted.initVector());

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(HEX.formatHex(decrypted)).isEqualTo(HEX.formatHex(input.getBytes()));
        softly.assertThat(new String(decrypted)).isEqualTo(input);
        softly.assertAll();
    }

    private static Stream<Arguments> encryptTestData() {
        return Stream.of(
                Arguments.of(
                        "abcd",
                        "6b002342bbeb80b23d48c332d39f59dc"
                ),
                Arguments.of(
                        "abcdefghabcdefgh",
                        "6e8e4007c1012288fce6a30332f39d10a2c9cdd716e61a29c780227f4bf9ae3f"
                )
        );
    }

    private static Stream<Arguments> roundTripTestData() {
        return Stream.of(
                Arguments.of("abcd"),
                Arguments.of("abcdefghabcdefgh")
        );
    }
}