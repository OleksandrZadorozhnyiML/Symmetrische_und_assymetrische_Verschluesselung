import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;

public class CryptoDecEncComparison {

    private static final int WARMUP_ITERATIONS = 10000;
    private static final int N_REPETITIONS = 100;
    private static final String TEST_TEXT = "Dies ist ein Testtext für den Vergleich.";

    public static void main(String[] args) throws Exception {
        // Schlüssel-Vorbereitung (einmalig)
        SecretKey aesKey = KeyGenerator.getInstance("AES").generateKey();
        KeyPair rsaKey = KeyPairGenerator.getInstance("RSA").generateKeyPair();

        // Ein fester IV für AES, damit wir denselben für Ver- und Entschlüsselung nutzen können
        byte[] aesIv = new byte[16];
        new SecureRandom().nextBytes(aesIv);
        IvParameterSpec ivSpec = new IvParameterSpec(aesIv);

        // Vorab-Generierung der Geheimtexte für die Entschlüsselungs-Messung
        String caesarCipherText = caesarEncrypt(TEST_TEXT, 3);
        String vigenereCipherText = vigenereEncrypt(TEST_TEXT, "KEY");
        byte[] aesCipherText = aesBlockEncrypt(TEST_TEXT, aesKey, ivSpec);
        byte[] rsaCipherText = rsaEncrypt(TEST_TEXT, rsaKey);

        System.out.println("Starte Experiment (Encryption vs. Decryption) mit n = " + N_REPETITIONS + "...");

        // --- CAESAR ---
        System.out.println("\n--- Caesar ---");
        runFullTest("Caesar Encrypt", () -> caesarEncrypt(TEST_TEXT, 3));
        runFullTest("Caesar Decrypt", () -> caesarDecrypt(caesarCipherText, 3));

        // --- VIGENÈRE ---
        System.out.println("\n--- Vigenere ---");
        runFullTest("Vigenere Encrypt", () -> vigenereEncrypt(TEST_TEXT, "KEY"));
        runFullTest("Vigenere Decrypt", () -> vigenereDecrypt(vigenereCipherText, "KEY"));

        // --- AES-CBC ---
        System.out.println("\n--- AES-CBC ---");
        runFullTest("AES-CBC Encrypt", () -> aesBlockEncrypt(TEST_TEXT, aesKey, ivSpec));
        runFullTest("AES-CBC Decrypt", () -> aesBlockDecrypt(aesCipherText, aesKey, ivSpec));

        // --- RSA-2048 ---
        System.out.println("\n--- RSA-2048 ---");
        runFullTest("RSA-2048 Encrypt", () -> rsaEncrypt(TEST_TEXT, rsaKey));
        runFullTest("RSA-2048 Decrypt", () -> rsaDecrypt(rsaCipherText, rsaKey));
    }

    private static void runFullTest(String name, CryptoOperation operation) throws Exception {
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            operation.execute();
        }

        long totalDuration = 0;
        for (int i = 0; i < N_REPETITIONS; i++) {
            long start = System.nanoTime();
            operation.execute();
            long end = System.nanoTime();
            totalDuration += (end - start);
        }

        long averageDuration = totalDuration / N_REPETITIONS;
        System.out.printf("%-20s Durchschnitt: %10d ns\n", name, averageDuration);
    }

    @FunctionalInterface
    interface CryptoOperation {
        void execute() throws Exception;
    }

    // ==========================================
    // --- CAESAR IMPLEMENTIERUNG ---
    // ==========================================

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

    private static String caesarDecrypt(String text, int shift) {
        // Entschlüsselung ist Verschlüsselung mit umgekehrtem Shift
        return caesarEncrypt(text, 26 - (shift % 26));
    }

    // ==========================================
    // --- VIGENÈRE IMPLEMENTIERUNG ---
    // ==========================================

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

    private static String vigenereDecrypt(String text, String key) {
        StringBuilder res = new StringBuilder();
        text = text.toUpperCase();
        key = key.toUpperCase();
        for (int i = 0, j = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isLetter(c)) {
                // Mathematische Umkehrung der Addition
                res.append((char) ((c - key.charAt(j) + 26) % 26 + 'A'));
                j = (j + 1) % key.length();
            } else res.append(c);
        }
        return res.toString();
    }

    // ==========================================
    // --- AES-CBC IMPLEMENTIERUNG ---
    // ==========================================

    // IV wurde als Parameter hinzugefügt, um exakt denselben IV beim Ver- und Entschlüsseln zu nutzen
    private static byte[] aesBlockEncrypt(String text, SecretKey key, IvParameterSpec ivSpec) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);
        return cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
    }

    private static String aesBlockDecrypt(byte[] cipherText, SecretKey key, IvParameterSpec ivSpec) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);
        byte[] decryptedBytes = cipher.doFinal(cipherText);
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }

    // ==========================================
    // --- RSA IMPLEMENTIERUNG ---
    // ==========================================

    private static byte[] rsaEncrypt(String text, KeyPair keyPair) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, keyPair.getPublic());
        return cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
    }

    private static String rsaDecrypt(byte[] cipherText, KeyPair keyPair) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        // Entschlüsselung benötigt den privaten Schlüssel (Private Key)
        cipher.init(Cipher.DECRYPT_MODE, keyPair.getPrivate());
        byte[] decryptedBytes = cipher.doFinal(cipherText);
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }
}