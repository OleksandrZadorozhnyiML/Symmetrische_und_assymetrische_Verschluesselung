//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        System.out.printf("Hello and welcome to the Cryptographie experiments!");

        System.out.println("Starte den Vergleich von 4 Verschluesseungsmethoden aus der Main-Klasse.");

        try {
            // Aufruf der main-Methode von CryptoComparison
            // Wir übergeben ein leeres String-Array, da die Methode das erwartet
            CryptoComparison.main(new String[0]);

        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("Starte den Vergleich von 4 Verschluesseungsmethoden auf Datein unterschiedlicher Grosse aus der Main-Klasse.");

        try {
            // Aufruf der main-Methode von CryptoBenchmark
            // Wir übergeben ein leeres String-Array, da die Methode das erwartet
            CryptoBenchmark.main(new String[0]);

        } catch (Exception e) {
            e.printStackTrace();
        }


        System.out.println("Starte den Vergleich von 4 Verschluesseungsmethoden: Verschlüsserung vs Entschlüsserung.");

        try {
            // Aufruf der main-Methode von CryptoDecEncComparison
            // Wir übergeben ein leeres String-Array, da die Methode das erwartet
            CryptoDecEncComparison.main(new String[0]);

        } catch (Exception e) {
            e.printStackTrace();
        }


    }
}