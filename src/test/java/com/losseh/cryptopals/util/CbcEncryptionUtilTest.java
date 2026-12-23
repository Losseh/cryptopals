package com.losseh.cryptopals.util;

import com.losseh.cryptopals.model.CbcEncryptionResult;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CbcEncryptionUtilTest {

    private static final HexFormat HEX = HexFormat.of();
    private static final byte[] KEY = "abcdEFGH12345678".getBytes(StandardCharsets.UTF_8);
    private static final byte[] FIXED_IV = createFixedIv(0x03);

    private final CbcEncryptionUtil testee = new CbcEncryptionUtil(
            new EcbEncryptionUtil(),
            new Pkcs7PaddingUtil(),
            new Xor()
    );

    @ParameterizedTest
    @MethodSource("encryptTestData")
    void shouldEncryptWithExplicitInitVector(String input, String expectedHex) {
        CbcEncryptionResult actual = testee.encrypt(
                input.getBytes(StandardCharsets.UTF_8), KEY, FIXED_IV);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(HEX.formatHex(actual.encryptedBytes())).isEqualTo(expectedHex);
        softly.assertThat(actual.initVector()).isEqualTo(FIXED_IV);
        softly.assertAll();
    }

    @ParameterizedTest
    @MethodSource("roundTripTestData")
    void shouldEncryptWithRandomInitVectorAndDecrypt(String input) {
        byte[] inputBytes = input.getBytes(StandardCharsets.UTF_8);
        CbcEncryptionResult encrypted = testee.encrypt(inputBytes, KEY);
        byte[] decrypted = testee.decrypt(encrypted.encryptedBytes(), KEY, encrypted.initVector());

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(encrypted.initVector()).hasSize(16);
        softly.assertThat(HEX.formatHex(decrypted)).isEqualTo(HEX.formatHex(inputBytes));
        softly.assertThat(new String(decrypted, StandardCharsets.UTF_8)).isEqualTo(input);
        softly.assertAll();
    }

    @Test
    void shouldUseDifferentRandomInitVectorForEachEncryption() {
        byte[] input = "same plaintext".getBytes(StandardCharsets.UTF_8);

        CbcEncryptionResult first = testee.encrypt(input, KEY);
        CbcEncryptionResult second = testee.encrypt(input, KEY);

        assertThat(first.initVector())
                .as("random IVs should differ")
                .isNotEqualTo(second.initVector());
        assertThat(HEX.formatHex(first.encryptedBytes()))
                .as("ciphertexts with different IVs should differ")
                .isNotEqualTo(HEX.formatHex(second.encryptedBytes()));
    }

    @Test
    void shouldRejectInvalidInitVectorLengthOnEncrypt() {
        assertThatThrownBy(() -> testee.encrypt("abcd".getBytes(StandardCharsets.UTF_8), KEY, new byte[15]))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("init vector");
    }

    @Test
    void shouldRejectInvalidInitVectorLengthOnDecrypt() {
        byte[] ciphertext = testee.encrypt("abcd".getBytes(StandardCharsets.UTF_8), KEY).encryptedBytes();

        assertThatThrownBy(() -> testee.decrypt(ciphertext, KEY, new byte[12]))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("init vector");
    }

    @Test
    void shouldRejectMisalignedCiphertextOnDecrypt() {
        assertThatThrownBy(() -> testee.decrypt(new byte[15], KEY, FIXED_IV))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("multiple of 16");
    }

    private static byte[] createFixedIv(int value) {
        byte[] iv = new byte[16];
        Arrays.fill(iv, (byte) value);
        return iv;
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
                Arguments.of("abcdefghabcdefgh"),
                Arguments.of("")
        );
    }
}
