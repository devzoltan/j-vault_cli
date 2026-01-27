# Sicherheitsrichtlinien

## Unterstützte Versionen

| Version | Unterstützt          |
| ------- | -------------------- |
| 1.0.x   | :white_check_mark:   |

## Sicherheitshinweise

**WICHTIG:** J-Vault ist ein **Lernprojekt** und sollte **NICHT** für produktive Zwecke verwendet werden.

### Bekannte Einschränkungen

J-Vault hat folgende sicherheitsrelevante Einschränkungen:

1. **Kein professionelles Security Audit**
   - Der Code wurde nicht von Sicherheitsexperten überprüft
   - Keine Garantie für die Korrektheit der Implementierung
   - Keine Haftung für Datenverluste

2. **Fehlende Features**
   - Keine Zwei-Faktor-Authentifizierung
   - Kein Schutz vor Keyloggern
   - Keine Clipboard-Sicherheit
   - Keine automatischen Sicherheits-Updates

3. **Lokale Speicherung**
   - Alle Daten werden lokal gespeichert
   - Bei Verlust von `vault.dat` oder Vergessen des Passworts sind Daten unwiederbringlich
   - Keine automatischen Backups

### Verwendete Kryptografie

J-Vault implementiert moderne kryptografische Standards:

#### Verschlüsselung
- **Algorithmus:** AES-256-GCM
- **Modus:** Galois/Counter Mode (GCM)
- **Tag-Länge:** 128 Bit
- **IV-Länge:** 12 Bytes (zufällig pro Verschlüsselung)

#### Key Derivation
- **Algorithmus:** PBKDF2 mit HMAC-SHA256
- **Iterationen:** 100.000
- **Salt-Länge:** 16 Bytes (zufällig pro Tresor)
- **Key-Länge:** 256 Bit

#### Zufallszahlen
- **Quelle:** `java.security.SecureRandom`
- **Verwendung:** IV-Generierung, Salt-Generierung

### Sicherheits-Best-Practices

Wenn Sie J-Vault dennoch verwenden möchten:

1. **Starkes Master-Passwort**
   - Mindestens 16 Zeichen
   - Kombination aus Groß-/Kleinbuchstaben, Zahlen, Sonderzeichen
   - Keine Wörterbuchwörter
   - Einzigartig für J-Vault

2. **Regelmäßige Backups**
   - Erstellen Sie regelmäßig Backups (Menüpunkt 4)
   - Bewahren Sie Backups an einem sicheren, externen Ort auf
   - Verschlüsseln Sie Backups zusätzlich (z.B. mit VeraCrypt)

3. **Sichere Umgebung**
   - Verwenden Sie J-Vault nur auf vertrauenswürdigen Systemen
   - Stellen Sie sicher, dass Ihr System frei von Malware ist
   - Verwenden Sie Festplattenverschlüsselung (BitLocker, FileVault, LUKS)

4. **Datei-Sicherheit**
   - Versionieren Sie `vault.dat` NICHT in Git
   - Speichern Sie `vault.dat` NICHT in Cloud-Diensten
   - Löschen Sie alte Backups sicher

5. **System-Updates**
   - Halten Sie Java aktuell
   - Halten Sie Ihr Betriebssystem aktuell
   - Halten Sie J-Vault aktuell

## Sicherheitslücken melden

### Bitte NICHT öffentlich melden

Wenn Sie eine Sicherheitslücke in J-Vault finden, melden Sie diese **NICHT** über öffentliche Issues.

### Meldeprozess

1. **E-Mail senden** (falls Repository-Owner E-Mail angegeben hat)
   - Beschreiben Sie die Schwachstelle detailliert
   - Fügen Sie Schritte zur Reproduktion hinzu
   - Fügen Sie ggf. Proof-of-Concept bei

2. **Vertraulichkeit**
   - Veröffentlichen Sie die Schwachstelle nicht vor einem Fix
   - Geben Sie uns mindestens 90 Tage Zeit zur Behebung

3. **Anerkennung**
   - Wir werden Sie in den Release Notes erwähnen (falls gewünscht)
   - Wir informieren Sie über den Status der Behebung

### Was gilt als Sicherheitslücke?

- Umgehung der Verschlüsselung
- Schwachstellen in der Kryptografie
- Möglichkeit, Daten ohne Master-Passwort zu entschlüsseln
- Injection-Angriffe
- Privilege Escalation
- Denial of Service
- Datenlecks

### Was gilt NICHT als Sicherheitslücke?

Da J-Vault ein Lernprojekt ist, sind folgende Punkte **bekannte Einschränkungen** und keine zu meldenden Sicherheitslücken:

- Fehlende Zwei-Faktor-Authentifizierung
- Fehlende Clipboard-Sicherheit
- Fehlender Keylogger-Schutz
- Fehlende Cloud-Synchronisation
- Fehlende automatische Backups
- Lokale Speicherung der Daten

## Sicherheitsempfehlungen für Entwickler

### Code Review

- Alle kryptografie-relevanten Änderungen benötigen gründliche Review
- Verwenden Sie keine eigenen Krypto-Implementierungen
- Nutzen Sie etablierte Bibliotheken (Java Crypto API)

### Dependencies

- Halten Sie Dependencies aktuell (Dependabot ist aktiviert)
- Prüfen Sie Dependencies auf bekannte Schwachstellen
- Verwenden Sie nur vertrauenswürdige Bibliotheken

### Secrets

- Committen Sie NIEMALS Secrets ins Repository
- Verwenden Sie `.gitignore` für sensible Dateien
- Prüfen Sie Commits vor dem Push

### Input Validation

- Validieren Sie alle Benutzereingaben
- Verwenden Sie Prepared Statements (wo zutreffend)
- Escapen Sie Output korrekt

## Alternative Lösungen

Für produktive Nutzung empfehlen wir:

### Desktop-Lösungen
- **KeePassXC** - Open Source, lokal
- **Bitwarden** - Open Source, selbst-hostbar
- **1Password** - Kommerziell

### Cloud-Lösungen
- **Bitwarden** - Open Source
- **1Password** - Kommerziell
- **Dashlane** - Kommerziell

### Enterprise-Lösungen
- **HashiCorp Vault**
- **CyberArk**
- **AWS Secrets Manager**

## Weitere Informationen

- [OWASP Cryptographic Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html)
- [NIST Guidelines on Password Management](https://pages.nist.gov/800-63-3/sp800-63b.html)
- [Java Cryptography Architecture](https://docs.oracle.com/en/java/javase/17/security/java-cryptography-architecture-jca-reference-guide.html)

## Disclaimer

Die Entwickler von J-Vault übernehmen **keine Haftung** für:
- Datenverluste
- Sicherheitsvorfälle
- Unautorisierten Zugriff
- Produktive Nutzung trotz Warnung

**Verwenden Sie J-Vault ausschließlich zu Lernzwecken.**

## Schwachstellen melden

Bitte melden Sie Sicherheitslücken **privat** und erstellen Sie **keine öffentlichen Issues**.

**Bevorzugt (GitHub):**
- Nutzen Sie in GitHub den Bereich **Security → Report a vulnerability** (Private Vulnerability Reporting / Security Advisories).

**Wenn GitHub-Reporting nicht möglich ist:**
- Erstellen Sie einen privaten Kommunikationskanal (z.B. E-Mail) und dokumentieren Sie diesen Abschnitt entsprechend.

### Was wir brauchen

- Eine klare Beschreibung der Schwachstelle
- Schritte zur Reproduktion (PoC, wenn möglich)
- Betroffene Version(en) und Umgebung (OS, Java-Version)
- Mögliche Auswirkungen (Impact)
- Optional: Vorschlag für einen Fix

### Reaktionszeiten (Best Effort)

- Bestätigung der Meldung: innerhalb von 72 Stunden
- Erste Einschätzung/Plan: innerhalb von 7 Tagen

