# Technische Dokumentation - J-Vault

## 1. Architektur

Die Anwendung folgt einer einfachen 3-Schichten-Architektur:

- **Model (SecretEntry):** Datenmodell für einen Passwort-Eintrag
- **Service (CryptoUtils, VaultManager):** Geschäftslogik und Kryptografie
- **CLI (Main):** Benutzerschnittstelle

### Komponenten

#### SecretEntry (Model)

Ein einfaches POJO (Plain Old Java Object), das einen Passwort-Eintrag repräsentiert:

- `serviceName`: Name des Dienstes (z.B. "GitHub")
- `username`: Benutzername
- `password`: Passwort im Klartext (nur im Speicher)

Implementiert `Serializable` für die JSON-Verarbeitung durch Jackson.

#### CryptoUtils (Service)

Die Kryptografie-Engine, verantwortlich für:

- **Verschlüsselung:** AES-256-GCM
- **Entschlüsselung:** AES-256-GCM
- **Key Derivation:** PBKDF2-HMAC-SHA256
- **Zufallszahlen:** SecureRandom für IVs und Salts

**Konfiguration:**
- Algorithmus: AES-256-GCM (Authenticated Encryption)
- PBKDF2-Iterationen: 100.000
- Key-Länge: 256 Bit
- IV-Länge: 12 Bytes (zufällig pro Verschlüsselung)
- Salt-Länge: 16 Bytes (zufällig pro Tresor)
- GCM Tag-Länge: 128 Bit

#### VaultManager (Controller)

Verwaltet die Dateioperationen und orchestriert die Kryptografie:

- Laden und Speichern von `vault.dat`
- Konvertierung zwischen Java-Objekten und JSON (Jackson)
- Aufruf von CryptoUtils für Ver-/Entschlüsselung
- Verwaltung der Secrets-Liste im Speicher
- **Backup-Verwaltung:**
  - `createBackup()`: Erstellt Backup mit Zeitstempel im `backups/` Ordner
  - `listBackups()`: Listet alle verfügbaren Backups (sortiert, neueste zuerst)
  - `restoreBackup(filename)`: Stellt Backup wieder her (mit automatischer Sicherung der aktuellen Datei)

## 2. Verschlüsselungsprozess

### Speichern (Encryption Flow)

1. **Java-Objekte → JSON:**
   - Liste von `SecretEntry`-Objekten wird durch Jackson in JSON konvertiert
   - Beispiel: `[{"serviceName":"GitHub","username":"user","password":"pass123"}]`

2. **JSON → Verschlüsselter Content:**
   - `CryptoUtils.encrypt()` wird aufgerufen mit:
     - JSON-String (Klartext)
     - Master-Passwort
     - Salt (16 Bytes, zufällig beim ersten Anlegen)
   - Ein neuer zufälliger IV (12 Bytes) wird generiert
   - Aus Master-Passwort + Salt wird via PBKDF2 ein 256-Bit AES-Key abgeleitet
   - Der JSON-String wird mit AES-GCM verschlüsselt
   - Rückgabe: JSON mit `{"iv":"base64","data":"base64-ciphertext"}`

3. **Vault-Wrapper erstellen:**
   - Ein JSON-Wrapper wird erstellt:
     ```json
     {
       "version": 1,
       "salt": "base64-salt",
       "content": "{\"iv\":\"...\",\"data\":\"...\"}"
     }
     ```

4. **Datei schreiben:**
   - Der Wrapper wird als UTF-8-Text in `vault.dat` geschrieben

### Laden (Decryption Flow)

1. **Datei lesen:**
   - `vault.dat` wird als UTF-8-String geladen

2. **Vault-Wrapper parsen:**
   - JSON wird geparst zu Map
   - Salt und verschlüsselter Content werden extrahiert

3. **Entschlüsselung:**
   - `CryptoUtils.decrypt()` wird aufgerufen mit:
     - Verschlüsseltem Content (JSON mit IV + Data)
     - Master-Passwort
     - Salt
   - IV und Ciphertext werden aus dem JSON extrahiert
   - Key wird aus Passwort + Salt via PBKDF2 abgeleitet
   - AES-GCM-Entschlüsselung wird durchgeführt
   - **Erfolg:** Klartext-JSON wird zurückgegeben
   - **Fehler:** Exception (falsches Passwort oder beschädigte Datei)

4. **JSON → Java-Objekte:**
   - Der entschlüsselte JSON-String wird durch Jackson geparst
   - Ergebnis: `List<SecretEntry>`

## 3. Datenstruktur

### Vor der Verschlüsselung (Secrets als JSON)

```json
[
  {
    "serviceName": "GitHub",
    "username": "user@example.com",
    "password": "secretPassword123"
  },
  {
    "serviceName": "Facebook",
    "username": "myname",
    "password": "anotherPassword456"
  }
]
```

### Nach der Verschlüsselung (vault.dat)

```json
{
  "version": 1,
  "salt": "Xy7K9mP2Qw8Zv1Bn3Lp5==",
  "content": "{\"iv\":\"Abc123Def456Ghi=\",\"data\":\"Jk7Mn9Pq2Rs5Tu8Vw0Xy3...\"}"
}
```

## 4. Sicherheitsüberlegungen

### Stärken

- **AES-GCM:** Moderne Authenticated Encryption verhindert Manipulation
- **PBKDF2:** 100.000 Iterationen erschweren Brute-Force-Angriffe
- **Zufällige Salts:** Jeder Tresor hat einen einzigartigen Salt
- **Zufällige IVs:** Jede Speicherung verwendet einen neuen IV
- **UTF-8:** Konsistente Zeichenkodierung

### Schwächen (daher nur Lernprojekt!)

- **Keine Memory Protection:** Passwörter liegen im Klartext im RAM
- **Kein Schutz vor Keyloggern:** Master-Passwort kann abgefangen werden
- **Keine Clipboard-Sicherheit:** Manuelle Kopie erforderlich
- **Kein Audit:** Code nicht professionell geprüft
- **Backups erfordern manuelles Handeln:** Keine automatische, zeitgesteuerte Backup-Erstellung
- **Keine Rate Limiting:** Brute-Force-Angriffe auf `vault.dat` sind theoretisch möglich

## 5. Dependencies

Das Projekt verwendet folgende externe Bibliotheken:

- **Jackson Databind (2.18.2):**
  - JSON-Serialisierung und -Deserialisierung
  - Konvertierung zwischen Java-Objekten und JSON-Strings

Alle kryptografischen Funktionen verwenden die Java Standard Library (`javax.crypto`), keine externen Krypto-Bibliotheken.

## 6. Build-System

Maven wird für das Build-Management verwendet:

- **maven-compiler-plugin:** Kompilierung mit Java 17
- **maven-shade-plugin:** Erstellt ein Fat JAR mit allen Dependencies

Das resultierende JAR ist vollständig eigenständig und kann ohne zusätzliche Classpath-Konfiguration ausgeführt werden.

## 7. Erweiterungsmöglichkeiten

Mögliche Verbesserungen für ein produktiveres System:

1. **Update/Delete-Operationen:** Aktuell nur Create/Read
2. **Passwort-Generator:** Sichere Passwörter generieren
3. **Stärke-Prüfung:** Warnung bei schwachen Passwörtern
4. **Clipboard-Integration:** Automatisches Kopieren mit Timeout
5. **Kategorien/Tags:** Organisation von Einträgen
6. **Suchfunktion:** Filtern nach Dienst/Benutzername
7. **Automatische Backups:** Zeitgesteuerte Backup-Erstellung (aktuell: manuelle Backups verfügbar)
8. **Zwei-Faktor-Authentifizierung:** Zusätzliche Sicherheitsschicht
9. **Memory Protection:** Überschreiben von Passwörtern im RAM
10. **Rate Limiting:** Schutz vor Brute-Force

## 8. Coding-Konventionen

- **Encoding:** UTF-8 überall (Quellcode, Dateien, Strings)
- **Sprache:** Deutsch für Dokumentation und Benutzerausgaben
- **Formatierung:** 4 Spaces Einrückung, LF Line Endings
- **Fehlerbehandlung:** Benutzerfreundliche Meldungen, keine Stack Traces in Standard-Output

## 9. Testing

Aktuell keine automatisierten Tests vorhanden. Für ein produktives System wären empfohlen:

- Unit-Tests für CryptoUtils (Ver-/Entschlüsselung)
- Unit-Tests für VaultManager (Speichern/Laden)
- Integration-Tests für End-to-End-Flows
- Test-Coverage: Mindestens 80%

## 10. Lizenz

MIT License - siehe [LICENSE](LICENSE) für Details.
