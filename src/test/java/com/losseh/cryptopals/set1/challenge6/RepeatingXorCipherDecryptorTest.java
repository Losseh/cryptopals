package com.losseh.cryptopals.set1.challenge6;

import com.losseh.cryptopals.set1.challenge3.SingleByteXorCipher;
import com.losseh.cryptopals.set1.model.DecryptionResult;
import com.losseh.cryptopals.util.Base64FileReader;
import com.losseh.cryptopals.util.FileReader;
import com.losseh.cryptopals.util.HammingDistanceUtil;
import com.losseh.cryptopals.util.Xor;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.HexFormat;

class RepeatingXorCipherDecryptorTest {

    private static final Path FILE = Path.of("src", "test", "resources", "challenge6", "6.txt");
    private static final String EXPECTED_KEY =
            "5465726d696e61746f7220583a204272696e6720746865206e6f697365";

    private final Xor xor = new Xor();
    private final FileReader fileReader = new FileReader();
    private final RepeatingXorCipherKeySizeFinder keySizeFinder = new RepeatingXorCipherKeySizeFinder(
            new HammingDistanceUtil(),
            new Base64FileReader(fileReader)
    );
    private final RepeatingXorCipherDecryptor testee = new RepeatingXorCipherDecryptor(
            new Base64FileReader(fileReader),
            new SingleByteXorCipher(xor),
            xor,
            keySizeFinder
    );

    @Test
    void shouldDecryptWithExplicitKeySize() {
        DecryptionResult actual = testee.decrypt(FILE, 29);

        assertResult(actual);
    }

    @Test
    void shouldDetectKeySizeAndDecrypt() {
        DecryptionResult actual = testee.decrypt(FILE);

        assertResult(actual);
    }

    private static void assertResult(DecryptionResult actual) {
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(HexFormat.of().formatHex(actual.key()))
                .as("key")
                .isEqualTo(EXPECTED_KEY);
        softly.assertThat(actual.decryptedText())
                .as("decrypted text")
                .contains("I'm like Samson -- Samson to Delilah");
        softly.assertAll();
    }
}
