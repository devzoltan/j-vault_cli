# Changelog

Alle wesentlichen Änderungen an diesem Projekt werden in dieser Datei dokumentiert.

Das Format basiert auf [Keep a Changelog](https://keepachangelog.com/de/1.0.0/),
und dieses Projekt folgt [Semantic Versioning](https://semver.org/lang/de/).

## 1.0.0 - 2025-01-25

### Hinzugefügt
- Initiales Release von J-Vault
- AES-256-GCM Verschlüsselung für Passwort-Speicherung
- PBKDF2-HMAC-SHA256 Key Derivation mit 100.000 Iterationen
- CLI-basierte Benutzeroberfläche
- Backup-System mit Zeitstempel
- Backup-Wiederherstellung mit automatischer Sicherung
- Umfassende Test-Suite (90%+ Coverage)
  - SecretEntryTest
  - CryptoUtilsTest
  - VaultManagerTest
- GitHub Actions CI/CD Pipeline
  - Multi-OS Tests (Linux, Windows, macOS)
  - Multi-JDK Tests (Java 17, 21)
  - Code Coverage Reports
- Vollständige Dokumentation
  - README.md mit Badges und Quick Start
  - FAQ.md mit häufigen Fragen
  - docs/architecture/ARCHITECTURE.md mit Architektur-Details
  - CONTRIBUTING.md mit Beitragsrichtlinien
  - SECURITY.md mit Sicherheitshinweisen
  - docs/architecture/TECHNICAL_DOCS.md mit technischen Details
- GitHub Templates
  - Bug Report Template
  - Feature Request Template
  - Pull Request Template
- Dependabot-Integration für automatische Dependency Updates
- .gitattributes für konsistente Line Endings
- .editorconfig für konsistente Code-Formatierung
- MIT Lizenz

### Features
- Neues Passwort speichern
- Alle Passwörter anzeigen (maskiert)
- Einzelnes Passwort anzeigen (vollständig)
- Backup erstellen
- Backup wiederherstellen
- Automatische Verschlüsselung bei Speicherung
- Lokale Datenspeicherung (vault.dat)
- Backup-Verzeichnis mit Zeitstempel-Dateien

### Sicherheit
- Authenticated Encryption mit AES-GCM
- Schutz vor Manipulation durch GCM-Tag
- Zufällige IVs für jede Verschlüsselung
- Zufälliger Salt pro Tresor
- Sichere Zufallszahlen-Generierung (SecureRandom)
- Key Derivation mit PBKDF2 (100.000 Iterationen)
- UTF-8 Encoding für alle Texte

### Technisch
- Java 17+ Unterstützung
- Maven Build-System
- Jackson für JSON-Serialisierung
- JUnit 5 für Testing
- JaCoCo für Code Coverage
- Multi-OS Kompatibilität

## Unreleased

### Behoben
- Vault-Dateipfade werden nun robust relativ zum konfigurierten Basisverzeichnis aufgelöst (z.B. JUnit @TempDir via "user.dir"), um Seiteneffekte zwischen Tests zu vermeiden.
- CryptoUtils erzwingt nun ein nicht-leeres Master-Passwort ("" wird abgelehnt), wie von den Tests erwartet.

### Geplant
- Update-Funktion für bestehende Passwörter
- Delete-Funktion für Passwörter
- Passwort-Generator
- Passwort-Stärke-Prüfung
- Such-Funktion
- Kategorien/Tags für Passwörter
- Export/Import (CSV)
- Clipboard-Integration
- Automatische Backup-Erstellung

### In Überlegung
- Grafische Benutzeroberfläche (JavaFX)
- Browser-Extensions
- Cloud-Synchronisation (optional)
- Zwei-Faktor-Authentifizierung
- Biometrische Authentifizierung
- Shared Vaults (Team-Funktionalität)
- Passwort-Historie
- Auto-Fill-Funktionalität

---

## Versions-Typ Erklärung

Basierend auf [Semantic Versioning](https://semver.org/lang/de/):

- **MAJOR** (1.0.0): Inkompatible API-Änderungen
- **MINOR** (0.1.0): Neue Funktionalität (abwärtskompatibel)
- **PATCH** (0.0.1): Bugfixes (abwärtskompatibel)

## Kategorie-Erklärung

- **Hinzugefügt** (`Added`): Neue Features
- **Geändert** (`Changed`): Änderungen an bestehender Funktionalität
- **Veraltet** (`Deprecated`): Features, die bald entfernt werden
- **Entfernt** (`Removed`): Entfernte Features
- **Behoben** (`Fixed`): Bugfixes
- **Sicherheit** (`Security`): Sicherheitsrelevante Änderungen
