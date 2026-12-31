import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;

public class CryptoComparison {

    private static final int WARMUP_ITERATIONS = 10000;
    private static final int N_REPETITIONS = 100; // Anzahl der Wiederholungen (n)
    private static final String TEST_TEXT = "Dies ist ein Testtext für den Vergleich.";

    public static void main(String[] args) throws Exception {
        // Schlüssel-Vorbereitung (einmalig)
        javax.crypto.SecretKey aesKey = javax.crypto.KeyGenerator.getInstance("AES").generateKey();
        java.security.KeyPair rsaKey = java.security.KeyPairGenerator.getInstance("RSA").generateKeyPair();

        System.out.println("Starte Experiment mit n = " + N_REPETITIONS + " Wiederholungen...");

        // Die Messungen
        runFullTest("Caesar", () -> caesarEncrypt(TEST_TEXT, 3));
        runFullTest("Vigenere", () -> vigenereEncrypt(TEST_TEXT, "KEY"));
        runFullTest("AES-CBC", () -> aesBlockEncrypt(TEST_TEXT, aesKey));
        runFullTest("RSA-2048", () -> rsaEncrypt(TEST_TEXT, rsaKey));
    }

    private static void runFullTest(String name, CryptoOperation operation) throws Exception {
        // 1. Warm-up
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            operation.execute();
        }

        // 2. N Wiederholungen messen
        long totalDuration = 0;
        for (int i = 0; i < N_REPETITIONS; i++) {
            long start = System.nanoTime();
            operation.execute();
            long end = System.nanoTime();
            totalDuration += (end - start);
        }

        // 3. Durchschnitt berechnen
        long averageDuration = totalDuration / N_REPETITIONS;
        System.out.println(name + " Durchschnitt: " + averageDuration + " ns");
    }

    // Funktionale Schnittstelle für die Mess-Methode
    @FunctionalInterface
    interface CryptoOperation {
        void execute() throws Exception;
    }

    // --- Implementierungen der Algorithmen ---

    private static String caesarEncrypt(String text, int shift) {
        StringBuilder res = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isLowerCase(c) ? 'a' : 'A';
                res.append((char) ((c - base + shift) % 26 + base));
            } else res.append(c);
        }
        return res.toString();
    }

    private static String vigenereEncrypt(String text, String key) {
        StringBuilder res = new StringBuilder();
        text = text.toUpperCase();
        key = key.toUpperCase();
        for (int i = 0, j = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isLetter(c)) {
                res.append((char) ((c + key.charAt(j) - 2 * 'A') % 26 + 'A'));
                j = (j + 1) % key.length();
            } else res.append(c);
        }
        return res.toString();
    }

    private static byte[] aesBlockEncrypt(String text, SecretKey key) throws Exception {
        // 1. Transformation für Blockchiffre mit Padding
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

        // 2. IV (Initialization Vector) erstellen - muss 16 Byte groß sein
        byte[] iv = new byte[16];
        new java.security.SecureRandom().nextBytes(iv);
        javax.crypto.spec.IvParameterSpec ivSpec = new javax.crypto.spec.IvParameterSpec(iv);

        // 3. Initialisieren
        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);

        // 4. Verschlüsseln (hier geschieht das Padding automatisch)
        return cipher.doFinal(text.getBytes());
    }

    private static byte[] rsaEncrypt(String text, KeyPair keyPair) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, keyPair.getPublic());
        return cipher.doFinal(text.getBytes());
    }
}