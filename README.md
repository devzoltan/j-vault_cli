<div align="center">

# 🔐 J-Vault

*Ein lokaler, verschlüsselter Passwort-Manager für die Kommandozeile.*

[![CI](https://github.com/devzoltan/J-Vault_java_V1.0/actions/workflows/ci.yml/badge.svg)](https://github.com/devzoltan/J-Vault_java_V1.0/actions/workflows/ci.yml)
[![Java](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://openjdk.org/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Coverage](https://img.shields.io/badge/Coverage-90%25%2B-brightgreen.svg)](https://github.com/devzoltan/J-Vault_java_V1.0/actions/workflows/ci.yml)

</div>

---

## 📖 Überblick

J-Vault ist ein **Lernprojekt**, das zeigt, wie man in Java einen einfachen verschlüsselten Datenspeicher implementiert. Die Anwendung speichert Passwörter und andere sensible Daten lokal in einer verschlüsselten Datei (`vault.dat`).

> [!WARNING]  
> **Wichtig:** Dies ist ein Übungsprojekt und sollte **nicht** für produktive Zwecke verwendet werden. Für den produktiven Einsatz nutzen Sie etablierte Passwort-Manager wie KeePassXC, Bitwarden oder 1Password.

---

## ✨ Features

- **AES-256-GCM Verschlüsselung:** Authenticated Encryption (GCM)
- **PBKDF2-HMAC-SHA256:** Key Derivation mit 100.000 Iterationen
- **Zufällige IVs:** Jede Speicherung verwendet einen neuen Initialization Vector
- **Zufälliger Salt:** Pro Tresor ein einzigartiger Salt (16 Bytes)
- **Lokale Speicherung:** Alle Daten bleiben auf Ihrem Gerät
- **Backup & Restore:** Automatische Backup-Verwaltung mit Zeitstempel
- **CLI-basiert:** Einfache Konsolenoberfläche
- **Multi-OS:** Getestet auf Linux, Windows und macOS
- **Hohe Test-Abdeckung:** 90%+ Code Coverage (JaCoCo)

---

## 🛠 Technologien

- **Java:** 17+
- **Build-Tool:** Maven 3.6+
- **Bibliotheken:**
  - Jackson (JSON-Serialisierung)
  - Java Cryptography Architecture (`javax.crypto`)
- **Testing:**
  - JUnit 5
  - JaCoCo (Code Coverage)

---

## 🚀 Installation & Build

### Voraussetzungen
- JDK 17 oder höher
- Maven 3.6 oder höher

Installation prüfen:
```bash
java -version
mvn -version
````

### Build-Prozess

1.  Repository klonen oder ZIP herunterladen
2.  In das Projektverzeichnis wechseln
3.  Build ausführen:

<!-- end list -->

```bash
mvn clean package
```

*Dies erstellt eine ausführbare JAR-Datei in `target/j-vault-1.0.0.jar`.*

-----

## 💻 Nutzung

Starten Sie die Anwendung:

```bash
java -jar target/j-vault-1.0.0.jar
```

### Exit Codes

  * `0` – Normaler Programmabschluss (aktuell auch bei "Zugriff verweigert" ohne Non-Zero Exit Code)

### Beim ersten Start

Wenn noch keine `vault.dat` existiert, wird beim ersten Start ein neuer Tresor erstellt. Das eingegebene Master-Passwort wird verwendet, um den Tresor zu verschlüsseln.

\<details\>
\<summary\>\<b\>Beispiel-Sitzung anzeigen (Klicken zum Ausklappen)\</b\>\</summary\>

> [\!NOTE]  
> Hinweis: Verwenden Sie in Demos ausschließlich Dummy-Daten.

```text
=== J-Vault v1.0.0 - Passwort-Tresor ===
Bitte Master-Passwort eingeben (zum Öffnen oder Erstellen): ********
Tresor erfolgreich geöffnet!

--- MENÜ ---
1. Neues Passwort speichern
2. Alle Passwörter anzeigen
3. Passwort anzeigen
4. Backup erstellen
5. Backup wiederherstellen
6. Beenden
Auswahl: 1

Dienst (z.B. Facebook): GitHub
Benutzername: demo-account
Passwort: ********
Eintrag gespeichert!
[INFO] Tresor gespeichert.

--- MENÜ ---
1. Neues Passwort speichern
2. Alle Passwörter anzeigen
3. Passwort anzeigen
4. Backup erstellen
5. Backup wiederherstellen
6. Beenden
Auswahl: 4

--- BACKUP ERSTELLEN ---
[INFO] Backup erstellt: backups/vault-backup-2025-01-25-221530.dat
Backup wurde erfolgreich erstellt.
```

\</details\>

-----

## 📁 Dateiformat

Die `vault.dat` wird als JSON-Datei mit folgendem Format gespeichert:

```json
{
  "version": 1,
  "salt": "base64-encoded-salt",
  "content": "{\"iv\":\"base64-iv\",\"data\":\"base64-ciphertext\"}"
}
```

  * **version:** Dateiformat-Version (für zukünftige Kompatibilität)
  * **salt:** Base64-kodierter Salt für PBKDF2 (16 Bytes)
  * **content:** Verschlüsselter JSON-String mit IV und Ciphertext

> Siehe [ARCHITECTURE.md](https://www.google.com/search?q=docs/architecture/ARCHITECTURE.md) für Details zur Architektur.

-----

## 🛡️ Sicherheitshinweise

### Was dieses Projekt NICHT ist

  * **Kein produktionsreifer Passwort-Manager:** Nutzen Sie für echte Passwörter etablierte Software
  * **Kein Security Audit:** Der Code wurde nicht professionell geprüft
  * **Kein Recovery:** Wenn `vault.dat` verloren geht oder das Master-Passwort vergessen wird, sind die Daten unwiederbringlich verloren
  * **Kein Schutz vor Keyloggern:** Die Eingabe des Master-Passworts kann theoretisch abgefangen werden
  * **Keine Clipboard-Integration:** Passwörter müssen manuell kopiert werden

### Was das Projekt demonstriert

  * Korrekte Verwendung von AES-GCM für Authenticated Encryption
  * Key Derivation mit PBKDF2
  * Sichere Zufallszahlen (`SecureRandom`)
  * Verwendung von Salts und IVs
  * UTF-8-Kodierung für Text

> Siehe [SECURITY.md](SECURITY.md) für ausführliche Informationen.

### Kryptografie-Details

  * **Algorithmus:** AES-256-GCM (Authenticated Encryption)
  * **Key Derivation:** PBKDF2-HMAC-SHA256
      * Iterationen: 100.000
      * Salt-Länge: 16 Bytes (zufällig pro Tresor)
      * Key-Länge: 256 Bit
  * **IV-Länge:** 12 Bytes (zufällig pro Verschlüsselung)
  * **GCM Tag-Länge:** 128 Bit

-----

## 🏗️ Projekt-Struktur

```text
J-Vault_java_V1.0/
├── .github/
│   ├── workflows/
│   │   └── ci.yml
│   ├── ISSUE_TEMPLATE/
│   ├── PULL_REQUEST_TEMPLATE.md
│   └── dependabot.yml
├── docs/
│   ├── architecture/
│   │   ├── ARCHITECTURE.md
│   │   └── TECHNICAL_DOCS.md
│   ├── screenshots/
│   │   └── README.md
│   ├── BUILD.md
│   ├── RELEASE_NOTES.md
│   └── RELEASING.md
├── src/
│   ├── main/java/com/jvault/
│   └── test/java/com/jvault/
├── pom.xml
├── .gitignore
├── .gitattributes
├── .editorconfig
├── LICENSE
├── README.md
├── FAQ.md
├── CONTRIBUTING.md
├── CODE_OF_CONDUCT.md
└── SECURITY.md
```

-----

## ⚙️ Entwicklung

### Tests ausführen

```bash
# Alle Tests
mvn test

# Tests mit Coverage Report
mvn clean test jacoco:report

# Coverage Report lokal ansehen
open target/site/jacoco/index.html
```

> [\!NOTE]  
> Hinweis: Auf Windows kann statt `open` z.B. der Explorer verwendet werden.

### Build

```bash
mvn compile
mvn clean package
mvn clean
```

### Code Quality

  * **JaCoCo:** Code Coverage (Ziel: 90%+)
  * **JUnit 5:** Test-Suite
  * **CI/CD:** GitHub Actions für automatisierte Tests
  * **Multi-OS:** Getestet auf Linux, Windows, macOS

-----

## 🤝 Beitragen

Beiträge sind willkommen. Bitte lesen Sie [CONTRIBUTING.md](https://www.google.com/search?q=CONTRIBUTING.md) für Details.

### Quick Start für Contributors

1.  Fork des Repositories erstellen
2.  Feature-Branch anlegen (`git checkout -b feature/AmazingFeature`)
3.  Änderungen committen (`git commit -m "feat: Add AmazingFeature"`)
4.  Branch pushen (`git push origin feature/AmazingFeature`)
5.  Pull Request öffnen

-----

## 📚 Weitere Informationen

### Dokumentation & Ressourcen

  * **[FAQ.md](https://www.google.com/search?q=FAQ.md)** – Frequently asked questions
  * **[docs/BUILD.md](https://www.google.com/search?q=docs/BUILD.md)** – Build & run commands
  * **[docs/architecture/ARCHITECTURE.md](https://www.google.com/search?q=docs/architecture/ARCHITECTURE.md)** – Architecture and design
  * **[docs/architecture/TECHNICAL\_DOCS.md](https://www.google.com/search?q=docs/architecture/TECHNICAL_DOCS.md)** – Technical details and roadmap
  * **[CONTRIBUTING.md](https://www.google.com/search?q=CONTRIBUTING.md)** – Contribution guidelines
  * **[CODE\_OF\_CONDUCT.md](https://www.google.com/search?q=CODE_OF_CONDUCT.md)** – Community rules
  * **[SECURITY.md](SECURITY.md)** – Security policy and vulnerability reporting
  * **[docs/RELEASING.md](https://www.google.com/search?q=docs/RELEASING.md)** – Release process

*Hinweis: Screenshots finden Sie unter `docs/screenshots/`.*

### Limitierungen

  * Keine Update/Delete-Funktionen (nur Create/Read)
  * Keine Passwort-Stärke-Prüfung
  * Keine Clipboard-Integration
  * Keine Zwei-Faktor-Authentifizierung
  * Keine Cloud-Synchronisation
  * Backups müssen manuell erstellt werden

> Siehe [TECHNICAL\_DOCS.md](https://www.google.com/search?q=docs/architecture/TECHNICAL_DOCS.md) für geplante Features.

-----

## ⚖️ Rechtliches & Kontakt

### Alternative Lösungen (für produktiven Einsatz)

  * **KeePassXC** – Open Source, lokal
  * **Bitwarden** – Open Source, Cloud/Self-hosted
  * **1Password** – Kommerziell
  * **Dashlane** – Kommerziell

### Disclaimer

Dieses Projekt dient ausschließlich zu Lernzwecken. Die Autoren übernehmen keine Haftung für Datenverlust oder Sicherheitsprobleme. Verwenden Sie für produktive Zwecke etablierte und geprüfte Passwort-Manager-Lösungen.

### Lizenz

Dieses Projekt steht unter der MIT-Lizenz. Siehe [LICENSE](https://www.google.com/search?q=LICENSE).

### Kontakt

Bei Fragen oder Problemen:

  * Issue in GitHub erstellen (Issues-Tab)
  * [FAQ.md](https://www.google.com/search?q=FAQ.md) lesen
  * Dokumentation unter `docs/architecture/` ansehen

<!-- end list -->
