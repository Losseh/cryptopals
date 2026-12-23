package com.losseh.cryptopals.set2.challenge10;

import com.losseh.cryptopals.util.*;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HexFormat;

import static org.assertj.core.api.Assertions.assertThat;

class CbcEncryptionChallenge10DecryptorTest {

    private static final HexFormat HEX = HexFormat.of();
    private static final byte[] KEY = "YELLOW SUBMARINE".getBytes(StandardCharsets.UTF_8);
    private static final byte[] INIT_VECTOR = HEX.parseHex("00".repeat(16));

    private final CbcEncryptionChallenge10Decryptor testee = new CbcEncryptionChallenge10Decryptor(
            new CbcEncryptionUtil(
                    new EcbEncryptionUtil(),
                    new Pkcs7PaddingUtil(),
                    new Xor()
            ),
            new Base64FileReader(
                    new FileReader()
            )
    );

    @Test
    void shouldDecrypt() {
        Path file = Path.of("src", "test", "resources", "challenge10", "10.txt");
        String actual = testee.decrypt(file, KEY, INIT_VECTOR);

        assertThat(actual).contains("'Cause why the freaks are jockin' like Crazy Glue");
    }
}