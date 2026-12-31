# Zusammenfassung: Symmetrische und Asymmetrische Verschlüsselung

---

## Überblick
Das Dokument verbindet eine formale mathematische Einführung in die Kryptographie mit Java-basierten Laufzeitexperimenten zu symmetrischen und asymmetrischen Verschlüsselungsverfahren.

## 1. Theoretische und mathematische Grundlagen

* **Historischer Rahmen und Formalisierung:**  
  Nach kurzen Rückblicken auf frühe Verfahren (Substitutionsverfahren im Alten Ägypten, Skytale im antiken Griechenland) wird Verschlüsselung als Tupel $(M, C, K, E, D, f)$ über Klartext-, Geheimtext- und Schlüsselräumen definiert. In der Praxis werden Nachrichten auf Blöcke oder Zahlenwerte bzw. Bitfolgen abgebildet.
* **Symmetrische Verschlüsselung:**  
  Verwendet denselben Schlüssel für Ver- und Entschlüsselung ($k_1 = k_2 = k$), was das Problem der sicheren Schlüsselverteilung mit sich bringt. Besprochen werden Strom- und Blockchiffren anhand von:
  * **Caesar-Chiffre** (einfache Substitution)
  * **Vigenère-Chiffre** (polyalphabetische Substitution)
  * **AES-128** (Blockchiffre, 10 Runden mit *SubBytes*, *ShiftRows*, *MixColumns* und *AddRoundKey*)
* **Asymmetrische Verschlüsselung:**  
  Nutzt ein Schlüsselpaar aus öffentlichem und privatem Schlüssel ($k_1 \neq k_2$). Am Beispiel von **RSA** ($n = p \cdot q$) werden die Korrektheit über den Satz von Fermat-Euler und die Sicherheit über die Schwierigkeit der Primfaktorzerlegung erläutert.

## 2. Experimenteller Vergleich (JVM-Benchmarks)

Die Messungen erfolgten auf demselben System mit Warm-up-Läufen (zur JIT-Optimierung der JVM) und Mittelwertbildung:

| Experiment | Aufbau | Zentrale Beobachtung |
| :--- | :--- | :--- |
| **Experiment 1** | Kurzer Testtext, 100 Wiederholungen | Symmetrische Verfahren sind klar schneller als RSA-2048 (`207.328 ns` vs. AES-CBC `41.675 ns`, Vigenère `9.319 ns`, Caesar `4.758 ns`). |
| **Experiment 2** | Dateien (1 KB, 10 KB, 100 KB), 50 Wiederholungen, Log-Skala | RSA-2048 (in 245-Byte-Blöcken) liegt über mehrere Größenordnungen über den symmetrischen Verfahren. |
| **Experiment 3** | Ver- vs. Entschlüsselung des Testtexts, Log-Skala | Bei symmetrischen Algorithmen sind beide Richtungen ähnlich oder die Entschlüsselung ist schneller (AES-CBC: `32.986 ns` vs. `10.974 ns`); bei RSA-2048 ist die Entschlüsselung deutlich langsamer (`194.336 ns` vs. `7.624.250 ns`). |

## 3. Fazit und Praxisbezug

Die Ergebnisse bestätigen die klassische Arbeitsteilung in der Kryptographie:
* **Symmetrische Algorithmen** (wie AES) eignen sich für große Datenmengen und hohen Durchsatz.
* **Asymmetrische Verfahren** (wie RSA) werden vor allem für den sicheren Schlüsselaustausch und digitale Signaturen eingesetzt und in der Praxis häufig mit symmetrischen Verfahren kombiniert.
