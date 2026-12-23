package com.losseh.cryptopals.util;

/**
 * Heuristic scorer that estimates how much a byte sequence looks like English plaintext.
 * Works directly on bytes so it never depends on the platform default charset.
 */
public final class TextScorer {

    private TextScorer() {
    }

    public static int score(byte[] bytes) {
        int score = 0;
        for (byte b : bytes) {
            int c = b & 0xFF;
            if (c == '\n' || c == '\r' || c == '\t') {
                continue;
            }
            if (c < 0x20 || c > 0x7E) {
                score -= 100;
            } else if (c == ' ') {
                score += 15;
            } else if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                score += 10;
            } else if (c >= '0' && c <= '9') {
                score += 1;
            } else {
                score -= 5;
            }
        }
        return score;
    }
}
