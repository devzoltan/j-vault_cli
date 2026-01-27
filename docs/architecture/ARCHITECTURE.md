# Architektur-Dokumentation

## Überblick

J-Vault ist eine CLI-basierte Passwort-Manager-Anwendung, die lokale verschlüsselte Speicherung von Zugangsdaten ermöglicht. Die Architektur folgt einer einfachen Schichtenstruktur mit klarer Trennung von Zuständigkeiten.

## Architektur-Diagramm

```
┌─────────────────────────────────────────────────────────┐
│                    CLI Interface                         │
│                      (Main.java)                         │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│                  Service Layer                           │
│  ┌────────────────────┐    ┌──────────────────────┐    │
│  │  VaultManager      │    │   CryptoUtils        │    │
│  │  - Vault-Verwaltung│◄───┤   - Verschlüsselung  │    │
│  │  - Backup-System   │    │   - Key Derivation   │    │
│  └────────────────────┘    └──────────────────────┘    │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│                   Model Layer                            │
│              ┌──────────────────┐                        │
│              │  SecretEntry     │                        │
│              │  - serviceName   │                        │
│              │  - username      │                        │
│              │  - password      │                        │
│              └──────────────────┘                        │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│                  Persistence Layer                       │
│  ┌────────────────────────────────────────────────┐    │
│  │            vault.dat (verschlüsselt)           │    │
│  │  {                                             │    │
│  │    "version": 1,                               │    │
│  │    "salt": "base64-salt",                      │    │
│  │    "content": "{iv:..., data:...}"            │    │
│  │  }                                             │    │
│  └────────────────────────────────────────────────┘    │
│  ┌────────────────────────────────────────────────┐    │
│  │     backups/ (Backup-Dateien)                  │    │
│  └────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘
```

## Komponenten-Beschreibung

### 1. CLI Interface Layer

**Klasse:** `Main.java`

**Verantwortlichkeiten:**
- Benutzereingaben verarbeiten
- Menü-System bereitstellen
- Ausgaben formatieren
- Benutzerinteraktion koordinieren

**Designentscheidungen:**
- Einfache Scanner-basierte Eingabe
- Textbasierte Menü-Führung
- Keine externen UI-Bibliotheken

### 2. Service Layer

#### VaultManager

**Verantwortlichkeiten:**
- Vault-Lebenszyklusverwaltung (Öffnen/Schließen)
- Secrets-Verwaltung (CRUD-Operationen)
- Backup-Funktionalität
- Persistierung koordinieren

**Kernmethoden:**
```java
boolean unlock(String masterPassword)
void addSecret(String service, String user, String pass)
List<SecretEntry> getSecrets()
boolean createBackup()
List<String> listBackups()
boolean restoreBackup(String filename)
```

**Designentscheidungen:**
- Zustandsbehaftet (hält aktuelles Passwort und Salt)
- Defensive Kopien bei Rückgabe von Secrets
- Automatisches Speichern nach Änderungen

#### CryptoUtils

**Verantwortlichkeiten:**
- AES-256-GCM Verschlüsselung/Entschlüsselung
- PBKDF2 Key Derivation
- Sichere Zufallszahlen-Generierung

**Kernmethoden:**
```java
String encrypt(String plaintext, String password, byte[] salt)
String decrypt(String encryptedJson, String password, byte[] salt)
byte[] generateRandomBytes(int length)
```

**Designentscheidungen:**
- Stateless (keine Instanzvariablen)
- Alle Methoden static
- Verwendet Jackson für JSON-Serialisierung
- IV und Ciphertext in JSON-Format

### 3. Model Layer

#### SecretEntry

**Verantwortlichkeiten:**
- Datenmodell für einen Vault-Eintrag
- Serialisierung/Deserialisierung

**Attribute:**
- `serviceName`: Name des Dienstes
- `username`: Benutzername
- `password`: Passwort (Klartext in Memory)

**Designentscheidungen:**
- POJO mit Gettern/Settern
- Implementiert Serializable
- toString() maskiert Passwort

### 4. Persistence Layer

#### Dateiformat: vault.dat

```json
{
  "version": 1,
  "salt": "base64-encoded-16-byte-salt",
  "content": "{\"iv\":\"base64-iv\",\"data\":\"base64-ciphertext\"}"
}
```

**Struktur-Erklärung:**
- `version`: Format-Version (für Zukunfts-Kompatibilität)
- `salt`: Base64-kodierter Salt für PBKDF2
- `content`: Verschlüsselter JSON-String mit:
  - `iv`: Base64-kodierter Initialization Vector (12 Bytes)
  - `data`: Base64-kodierter verschlüsselter Payload

**Payload-Struktur** (vor Verschlüsselung):
```json
[
  {
    "serviceName": "GitHub",
    "username": "user123",
    "password": "pass456"
  }
]
```

## Datenfluss

### 1. Verschlüsselung (Speichern)

```
User Input (Passwort)
    ↓
VaultManager.addSecret()
    ↓
Secrets-Liste aktualisieren
    ↓
Liste → JSON (Jackson)
    ↓
CryptoUtils.encrypt()
    ├─ Master-Passwort + Salt → PBKDF2 → AES-Key
    ├─ Zufälliger IV generieren
    └─ Plaintext + IV + Key → AES-GCM → Ciphertext
    ↓
{iv, ciphertext} → JSON
    ↓
{version, salt, content} → vault.dat
```

### 2. Entschlüsselung (Laden)

```
vault.dat lesen
    ↓
JSON parsen → {version, salt, content}
    ↓
CryptoUtils.decrypt(content, password, salt)
    ├─ Password + Salt → PBKDF2 → AES-Key
    ├─ {iv, ciphertext} aus JSON extrahieren
    └─ Ciphertext + IV + Key → AES-GCM → Plaintext
    ↓
Plaintext → JSON → List<SecretEntry>
    ↓
VaultManager.secrets aktualisieren
```

### 3. Backup-Erstellung

```
VaultManager.createBackup()
    ↓
Prüfe vault.dat existiert
    ↓
Backup-Verzeichnis erstellen (falls nicht vorhanden)
    ↓
Zeitstempel generieren (yyyy-MM-dd-HHmmss)
    ↓
vault.dat → backups/vault-backup-{timestamp}.dat kopieren
```

### 4. Backup-Wiederherstellung

```
VaultManager.restoreBackup(filename)
    ↓
Prüfe Backup existiert
    ↓
Aktuelle vault.dat → vault-before-restore-{timestamp}.dat
    ↓
backups/{filename} → vault.dat kopieren
    ↓
Benutzer muss Anwendung neu starten
```

## Kryptografie-Details

### Key Derivation (PBKDF2)

```
Parameter:
- Algorithmus: PBKDF2WithHmacSHA256
- Iterationen: 100.000
- Salt-Länge: 16 Bytes
- Output-Key-Länge: 256 Bit

Master-Passwort + Salt + 100k Iterationen
    ↓
PBKDF2-HMAC-SHA256
    ↓
256-Bit AES-Key
```

### Verschlüsselung (AES-GCM)

```
Parameter:
- Algorithmus: AES-256-GCM
- IV-Länge: 12 Bytes
- Tag-Länge: 128 Bit

Plaintext + 256-Bit-Key + 12-Byte-IV
    ↓
AES-GCM
    ↓
Ciphertext (inklusive 128-Bit Authentication Tag)
```

## Sicherheitsmerkmale

### 1. Authenticated Encryption
- GCM-Modus bietet Verschlüsselung + Authentifizierung
- Schutz vor Manipulation (tampering)
- Verhinderung von Padding Oracle Attacks

### 2. Zufällige IVs
- Jede Verschlüsselung verwendet neuen IV
- Verhindert deterministisches Verschlüsseln
- Schutz vor Known-Plaintext Attacks

### 3. Starke Key Derivation
- 100.000 PBKDF2-Iterationen
- Schutz vor Brute-Force
- Zufälliger Salt pro Tresor

### 4. Keine Secrets im Code
- Keine hardcodierten Passwörter
- Keine Backdoors
- Transparente Implementierung

## Fehlerbehandlung

### Strategie

1. **Kryptografische Fehler:**
   - Bei Entschlüsselungsfehlern: Allgemeine Fehlermeldung
   - Keine Details über Fehlerursache (Security by Obscurity)

2. **Datei-I/O Fehler:**
   - Klare Fehlermeldungen
   - Automatische Backup-Erstellung vor kritischen Operationen

3. **Benutzereingaben:**
   - Validierung im UI-Layer
   - Graceful Degradation bei ungültigen Eingaben

### Exception-Hierarchie

```
Exception
├── IOException (Datei-Operationen)
├── GeneralSecurityException
│   ├── NoSuchAlgorithmException
│   ├── InvalidKeySpecException
│   └── AEADBadTagException (falsche Entschlüsselung)
└── JsonProcessingException (JSON-Parsing)
```

## Performance-Überlegungen

### PBKDF2-Iterationen
- **100.000 Iterationen** sind ein Kompromiss:
  - Ausreichend Schutz gegen Brute-Force
  - Akzeptable Performance (~100-200ms auf modernen CPUs)
  - Kein merklicher Delay beim Entsperren

### Speicher-Nutzung
- Secrets werden vollständig in Memory gehalten
- Für normale Nutzung (<1000 Einträge) kein Problem
- Bei sehr vielen Secrets: O(n) Speicherverbrauch

### Datei-Operationen
- Komplette Datei wird bei jeder Änderung neu geschrieben
- Für kleine Vaults (<1MB) vernachlässigbar
- Atomare Schreiboperationen verhindern Korruption

## Erweiterungsmöglichkeiten

### 1. Update/Delete Funktionen
```java
void updateSecret(int index, SecretEntry newEntry)
void deleteSecret(int index)
```

### 2. Passwort-Generator
```java
String generatePassword(int length, boolean includeSpecial)
```

### 3. Kategorien/Tags
```java
class SecretEntry {
    private List<String> tags;
    private String category;
}
```

### 4. Passwort-Stärke-Prüfung
```java
PasswordStrength checkPasswordStrength(String password)
```

### 5. Export/Import
```java
void exportToCSV(String filename)
void importFromCSV(String filename)
```

## Testing-Strategie

### Unit Tests
- **SecretEntryTest**: Datenmodell-Tests
- **CryptoUtilsTest**: Kryptografie-Tests
- **VaultManagerTest**: Vault-Logik-Tests

### Test Coverage
- Ziel: 90%+ Line Coverage
- Fokus auf kritische Pfade (Kryptografie, Persistierung)
- Edge Cases und Error Handling

### Integration Tests
- Komplette Workflows (Create → Save → Load → Decrypt)
- Backup/Restore-Szenarien
- Multi-OS Kompatibilität (CI/CD)

## Abhängigkeiten

### Externe Libraries

```xml
<dependencies>
    <!-- JSON-Verarbeitung -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
        <version>2.18.2</version>
    </dependency>
    
    <!-- Testing -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.11.4</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### Java Standard Library
- `javax.crypto.*` - Kryptografie
- `java.security.*` - Sicherheit
- `java.nio.file.*` - Datei-I/O
- `java.util.*` - Collections

## Deployment

### Build-Prozess

```bash
mvn clean package
```

Erstellt:
- `target/j-vault-1.0.0.jar` (Fat JAR mit allen Dependencies)

### Ausführung

```bash
java -jar j-vault-1.0.0.jar
```

### Systemanforderungen
- **JRE:** 17+
- **RAM:** <50 MB
- **Disk:** <10 MB
- **OS:** Linux, Windows, macOS

## Limitierungen

### Bekannte Einschränkungen

1. **Keine Update/Delete:** Nur Create/Read-Operationen
2. **Single-User:** Keine Mehrbenutzerfähigkeit
3. **Lokale Speicherung:** Keine Cloud-Sync
4. **CLI-Only:** Keine grafische Oberfläche
5. **Keine 2FA:** Nur Passwort-basiert
6. **Keine Clipboard:** Manuelles Kopieren erforderlich

### Design-Schulden

1. **Zustandsbehafteter VaultManager:** Könnte zu Problemen bei paralleler Nutzung führen
2. **Komplette Datei-Neugenerierung:** Ineffizient bei großen Vaults
3. **Fehlende Abstraktion:** Persistierung direkt in VaultManager

## Zukunftspläne

Siehe [TECHNICAL_DOCS.md](TECHNICAL_DOCS.md) für geplante Features und Roadmap.

## Referenzen

- [NIST Guidelines](https://csrc.nist.gov/publications/detail/sp/800-132/final)
- [OWASP Cryptographic Storage](https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html)
- [Java Crypto Architecture](https://docs.oracle.com/en/java/javase/17/security/java-cryptography-architecture-jca-reference-guide.html)
