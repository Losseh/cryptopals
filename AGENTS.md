# AGENTS.md

## Project goal

This repository contains Java 17 solutions to the [Cryptopals Crypto Challenges](https://cryptopals.com/).
It is an educational cryptography project: each challenge is implemented as a small, self-contained solver or utility and verified with tests against the official challenge data.

Currently implemented:

- Set 1, challenges 1–8: encoding, XOR ciphers, repeating-key XOR, AES-ECB mode and ECB detection
- Set 2, challenges 9–10: PKCS#7 padding and AES-CBC mode

The project is a plain Maven library. Do not reintroduce Spring Boot or other application frameworks unless the project actually needs a runtime/HTTP interface.

## Architecture

Base package: `com.losseh.cryptopals`

```
src/main/java/com/losseh/cryptopals/
├── model/                     # shared result records (e.g. CbcEncryptionResult)
├── set1/
│   ├── challenge3/ ...        # challenge-specific solvers/finders/decryptors
│   ├── challenge4/
│   ├── challenge6/
│   ├── challenge7/
│   ├── challenge8/
│   └── model/                 # set1 result records (DecryptionResult, ScoredSingleKeyDecryptionResult)
├── set2/
│   └── challenge10/
└── util/                      # reusable crypto primitives and I/O helpers
```

Key modules in `util`:

- `Xor` — fixed-length and repeating-key XOR
- `HammingDistanceUtil` — bit-level Hamming distance
- `Pkcs7PaddingUtil` — PKCS#7 pad/unpad with validation
- `EcbEncryptionUtil` — AES-ECB (no padding) encrypt/decrypt via JCA
- `CbcEncryptionUtil` — AES-CBC with random IV by default and explicit-IV overload for deterministic vectors/decryption
- `HexToBase64`, `BinaryConverter` — encoding helpers
- `TextScorer` — byte-level heuristic for ranking English plaintext candidates
- `FileReader`, `Base64FileReader` — file loading helpers

Design conventions:

- Challenge classes live under `setN/challengeM` and keep only the logic specific to that challenge.
- Reusable primitives belong in `util`, not in challenge packages.
- Dependencies are passed through constructors (`@RequiredArgsConstructor`), which keeps challenge classes easy to compose and test without a DI container.
- Results are immutable `record`s (`DecryptionResult`, `CbcEncryptionResult`, `ScoredSingleKeyDecryptionResult`).
- Challenge tests mirror the main package layout and load data from `src/test/resources/challengeN/`.
- Files are decoded with explicit charsets; never rely on the JVM default charset.
- Inputs are validated eagerly with `IllegalArgumentException` (or `IllegalStateException` for padding-related constraints) and error messages include useful context such as lengths or file paths.

## Build and test

Run the test suite with:

```bash
./mvnw test
```

For offline environments:

```bash
./mvnw -o test
```

The project targets Java 17 (`maven.compiler.release=17`) and compiles/tests with JDK 17 and newer.

Key dependencies:

- Lombok (`@RequiredArgsConstructor`, `@Slf4j`) — annotation processing configured in `pom.xml`
- StreamEx — used for concise stream/entry processing where it improves readability
- SLF4J + Logback — logging in solver classes
- JUnit Jupiter, AssertJ — tests
- `mvnw` — Maven wrapper; prefer it over a globally installed `mvn`

## Coding guidelines

- Keep classes small and focused on one responsibility; follow the existing `setN/challengeM` and `util` layout.
- Use Java 17 features freely: records, switch expressions, `HexFormat`, `var` for local variables.
- Prefer constructor injection via Lombok `@RequiredArgsConstructor`; avoid field injection and static mutable state.
- Use `@Slf4j` for solver logging; avoid `System.out` and noisy debug logging in production paths.
- Always specify `StandardCharsets.UTF_8` when converting text to/from bytes.
- Validate public method arguments and throw meaningful `IllegalArgumentException`/`IllegalStateException` messages.
- Prefer byte-level processing over converting candidate ciphertexts to `String` while scoring or comparing blocks.
- Do not add fixed IVs or fixed keys to general encryption paths. `CbcEncryptionUtil.encrypt(bytes, key)` must generate a fresh random IV (`SecureRandom`); use the explicit-IV overload only for deterministic tests, known-answer vectors, or challenge decryption.
- Keep PKCS#7 validation strict: non-empty block-aligned input, padding length in `[1, 16]`, and unsigned byte handling (`& 0xFF`).
- Keep cryptographic helpers deterministic and side-effect free unless they are explicitly I/O helpers.
- Avoid unused imports, unused fields and commented-out code. Clean up dead paths when refactoring.
- Prefer existing utilities over reimplementing encoding/XOR/padding logic.

### Tests

- Add tests for every new challenge solver and utility behavior.
- Put fixture files under `src/test/resources/challengeN/` and reference them with `Path.of("src", "test", "resources", "challengeN", "N.txt")`.
- Use JUnit 5/6 with AssertJ (`assertThat`, `SoftAssertions`) and parameterized tests (`@ParameterizedTest` + `@MethodSource`/`@ValueSource`).
- Name tests descriptively with `should...` (e.g. `shouldRejectInvalidPadding`, `shouldDecrypt`).
- Cover both valid behavior and negative/edge cases: empty input, invalid lengths, malformed data, invalid keys and boundary values.
- For challenge tests, assert meaningful content or exact expected values; use `SoftAssertions` when checking multiple related properties.
- Prefer temp files (`@TempDir`) for I/O tests instead of adding new fixture files when the scenario is synthetic.

### Add a new challenge

1. Create the solver/finder/decryptor under `src/main/java/com/losseh/cryptopals/setN/challengeM/` following the existing naming style.
2. Reuse `util` helpers and inject dependencies via constructor.
3. Add test resources under `src/test/resources/challengeM/` when needed.
4. Add a matching test under `src/test/java/com/losseh/cryptopals/setN/challengeM/`.
5. Document the new challenge in `README.md`.
6. Run `./mvnw test` before committing.

## Security note

This project is for learning cryptography. ECB mode and the toy XOR constructions are intentionally insecure and must not be used for real-world protection. The code should still follow good habits where they apply: random IVs, strict padding validation, explicit charsets and clear failure modes.
