import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Benchmark-Klasse zum Vergleich von Verschlüsselungsverfahren.
 * Testet Caesar, Vigenère, AES-CBC und RSA-2048 (mit Zerstückelung).
 */
public class CryptoBenchmark {

    // Anzahl der Durchläufe, um den JIT-Compiler zu trainieren
    private static final int WARMUP_ITERATIONS = 1000;
    // Anzahl der Messungen für die Durchschnittsbildung
    private static final int N_REPETITIONS = 50;

    @FunctionalInterface
    interface CryptoOperation {
        void execute() throws Exception;
    }

    public static void main(String[] args) throws Exception {
        int[] sizesKb = {1, 10, 100};

        // Schlüsselvorbereitung
        SecretKey aesKey = KeyGenerator.getInstance("AES").generateKey();
        KeyPair rsaKey = KeyPairGenerator.getInstance("RSA").generateKeyPair();

        System.out.println("Benchmark wird gestartet...");
        System.out.println("Konfiguration: " + N_REPETITIONS + " Wiederholungen pro Test.");

        for (int size : sizesKb) {
            System.out.println("\n===============================");
            System.out.println("TESTGRÖSSE: " + size + " KB");
            System.out.println("===============================");

            String data = generateData(size);

            // 1. Caesar
            runTest("Caesar", () -> caesarEncrypt(data, 3));

            // 2. Vigenère
            runTest("Vigenere", () -> vigenereEncrypt(data, "KEY"));

            // 3. AES-CBC (Blockchiffre)
            runTest("AES-CBC", () -> aesBlockEncrypt(data, aesKey));

            // 4. RSA (Zerstückelung)
            // Hinweis: RSA ist extrem langsam. Bei 100KB dauert es lange.
            if (size <= 100) {
                runTest("RSA-2048 (Chunked)", () -> rsaEncryptChunked(data, rsaKey));
            } else {
                System.out.println("RSA-2048: Übersprungen (zu zeitaufwendig bei mehr als 100KB)");
            }
        }
    }

    /**
     * Führt das Warm-up und die eigentliche Zeitmessung durch.
     */
    private static void runTest(String name, CryptoOperation op) throws Exception {
        // Warm-up Phase
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            op.execute();
        }

        // Mess Phase
        long totalDuration = 0;
        for (int i = 0; i < N_REPETITIONS; i++) {
            long start = System.nanoTime();
            op.execute();
            totalDuration += (System.nanoTime() - start);
        }

        long average = totalDuration / N_REPETITIONS;
        System.out.printf("%-20s Durchschnitt: %10d ns\n", name, average);
    }

    /**
     * Erzeugt Testdaten in der gewünschten Kilobyte-Größe.
     */
    private static String generateData(int kb) {
        StringBuilder sb = new StringBuilder();
        String base = "JavaCryptoBenchmarkText123"; // ca. 26 Bytes
        while (sb.length() < kb * 1024) {
            sb.append(base);
        }
        return sb.toString();
    }

    // --- ALGORITHMEN ---

    private static String caesarEncrypt(String text, int shift) {
        StringBuilder result = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isLowerCase(c) ? 'a' : 'A';
                result.append((char) ((c - base + shift) % 26 + base));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private static String vigenereEncrypt(String text, String key) {
        StringBuilder result = new StringBuilder();
        key = key.toUpperCase();
        for (int i = 0, j = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isLetter(c)) {
                char base = Character.isLowerCase(c) ? 'a' : 'A';
                result.append((char) ((Character.toUpperCase(c) + key.charAt(j) - 2 * 'A') % 26 + base));
                j = (j + 1) % key.length();
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private static byte[] aesBlockEncrypt(String text, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        byte[] iv = new byte[16]; // Statischer IV für reine Zeitmessung ok
        cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
        return cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * RSA Zerstückelung: Teilt die Daten in Chunks von 245 Bytes auf.
     */
    private static List<byte[]> rsaEncryptChunked(String text, KeyPair keyPair) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, keyPair.getPublic());

        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        int chunkSize = 245; // Limit für RSA-2048 ohne OAEP
        List<byte[]> results = new ArrayList<>();

        for (int i = 0; i < data.length; i += chunkSize) {
            int length = Math.min(data.length - i, chunkSize);
            results.add(cipher.doFinal(data, i, length));
        }
        return results;
    }
}