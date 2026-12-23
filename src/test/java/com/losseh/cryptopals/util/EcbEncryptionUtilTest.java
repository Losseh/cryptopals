package com.losseh.cryptopals.util;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EcbEncryptionUtilTest {

    private final EcbEncryptionUtil testee = new EcbEncryptionUtil();

    @Test
    void shouldEncryptWithECB() {
        byte[] actual = testee.encrypt(
                "A".repeat(48).getBytes(StandardCharsets.UTF_8),
                "abcdEFGHijklMNOP".getBytes(StandardCharsets.UTF_8));

        String actualHex = HexFormat.of().formatHex(actual);
        assertThat(actualHex.substring(0, 32)).isEqualTo("639ba865512311a2e6a60fac6c0efcf5");
        assertThat(actualHex.substring(32, 2 * 32)).isEqualTo("639ba865512311a2e6a60fac6c0efcf5");
        assertThat(actualHex.substring(2 * 32, 3 * 32)).isEqualTo("639ba865512311a2e6a60fac6c0efcf5");
    }

    @Test
    void shouldRoundTrip() {
        byte[] key = "abcdEFGHijklMNOP".getBytes(StandardCharsets.UTF_8);
        byte[] plaintext = "1234567890abcdef1234567890abcdef".getBytes(StandardCharsets.UTF_8);

        byte[] encrypted = testee.encrypt(plaintext, key);
        byte[] decrypted = testee.decrypt(encrypted, key);

        assertThat(decrypted).isEqualTo(plaintext);
    }

    @Test
    void shouldRejectInvalidKeyLength() {
        assertThatThrownBy(() -> testee.encrypt(new byte[16], new byte[15]))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("AES key");
    }
}
