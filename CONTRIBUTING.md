# Beitragen zu J-Vault

Vielen Dank für Ihr Interesse, zu J-Vault beizutragen! Dieses Dokument beschreibt den Prozess und die Richtlinien für Beiträge.

## Inhaltsverzeichnis

- [Code of Conduct](#code-of-conduct)
- [Erste Schritte](#erste-schritte)
- [Entwicklungsumgebung](#entwicklungsumgebung)
- [Wie kann ich beitragen?](#wie-kann-ich-beitragen)
- [Coding-Standards](#coding-standards)
- [Commit-Konventionen](#commit-konventionen)
- [Pull Request Prozess](#pull-request-prozess)
- [Testing](#testing)

## Code of Conduct

Dieses Projekt folgt einem respektvollen Umgang. Bitte seien Sie höflich und konstruktiv in Ihrer Kommunikation.

## Erste Schritte

1. **Forken Sie das Repository**
2. **Klonen Sie Ihren Fork**
   ```bash
   git clone https://github.com/devzoltan/J-Vault_java_V1.0.git
   cd J-Vault_java_V1.0
   ```
3. **Fügen Sie das Upstream-Repository hinzu**
   ```bash
   git remote add upstream https://github.com/devzoltan/J-Vault_java_V1.0.git
   ```

## Entwicklungsumgebung

### Voraussetzungen

- JDK 17 oder höher
- Maven 3.6+
- Git
- Eine Java-IDE (IntelliJ IDEA, Eclipse, VS Code)

### Projekt-Setup

```bash
# Dependencies installieren
mvn clean install

# Tests ausführen
mvn test

# Anwendung bauen
mvn clean package

# Anwendung starten
java -jar target/j-vault-1.0.0.jar
```

### Entwicklungs-Tools

Empfohlene IDE-Plugins:
- **IntelliJ IDEA:** SonarLint, CheckStyle
- **Eclipse:** SonarLint, CheckStyle
- **VS Code:** Language Support for Java, SonarLint

## Wie kann ich beitragen?

### Bug Reports

Bevor Sie einen Bug melden:
1. Prüfen Sie die [bestehenden Issues](../../issues)
2. Versuchen Sie, das Problem zu reproduzieren
3. Sammeln Sie relevante Informationen (OS, Java-Version, Fehlermeldungen)

Verwenden Sie das [Bug Report Template](.github/ISSUE_TEMPLATE/bug_report.md).

### Feature Requests

Bevor Sie ein Feature vorschlagen:
1. Prüfen Sie die [bestehenden Issues](../../issues)
2. Überlegen Sie, ob das Feature zum Projektumfang passt
3. Beschreiben Sie den Nutzen klar

Verwenden Sie das [Feature Request Template](.github/ISSUE_TEMPLATE/feature_request.md).

### Code-Beiträge

1. **Wählen Sie ein Issue** oder erstellen Sie eines
2. **Erstellen Sie einen Branch**
   ```bash
   git checkout -b feature/ihre-feature-beschreibung
   ```
3. **Implementieren Sie Ihre Änderungen**
4. **Fügen Sie Tests hinzu**
5. **Committen Sie Ihre Änderungen**
6. **Pushen Sie Ihren Branch**
7. **Erstellen Sie einen Pull Request**

## Coding-Standards

### Java-Konventionen

- **Sprache:** Kommentare und Dokumentation auf Deutsch
- **Encoding:** UTF-8
- **Einrückung:** 4 Leerzeichen (keine Tabs)
- **Zeilen:** Max. 120 Zeichen
- **Namenskonventionen:**
  - Klassen: `PascalCase`
  - Methoden: `camelCase`
  - Konstanten: `UPPER_SNAKE_CASE`
  - Variablen: `camelCase`

### Dokumentation

- Alle öffentlichen Klassen und Methoden benötigen JavaDoc
- Komplexe Logik sollte kommentiert werden
- README und andere Markdown-Dateien aktualisieren bei Bedarf

### Beispiel

```java
/**
 * Verschlüsselt einen Text mit AES-256-GCM.
 * 
 * @param plaintext Der zu verschlüsselnde Text
 * @param password Das Master-Passwort
 * @param salt Salt für Key Derivation
 * @return Verschlüsselter Text als JSON-String
 * @throws Exception Bei Verschlüsselungsfehlern
 */
public static String encrypt(String plaintext, String password, byte[] salt) throws Exception {
    // Implementierung...
}
```

## Commit-Konventionen

Wir folgen [Conventional Commits](https://www.conventionalcommits.org/):

```
<typ>[optionaler scope]: <beschreibung>

[optionaler body]

[optionale footer]
```

### Commit-Typen

- `feat`: Neue Funktion
- `fix`: Bugfix
- `docs`: Dokumentation
- `style`: Formatierung (keine Code-Änderung)
- `refactor`: Code-Refactoring
- `test`: Tests hinzufügen/ändern
- `chore`: Build-Prozess, Dependencies

### Beispiele

```bash
feat: Passwort-Stärke-Prüfung hinzugefügt

fix: Backup-Wiederherstellung bei leerer vault.dat

docs: FAQ um Abschnitt über Backups erweitert

test: Tests für CryptoUtils erweitert
```

## Pull Request Prozess

1. **Branch aktualisieren**
   ```bash
   git fetch upstream
   git rebase upstream/main
   ```

2. **Tests ausführen**
   ```bash
   mvn clean test
   ```

3. **Code Coverage prüfen**
   ```bash
   mvn test jacoco:report
   ```
   Minimum: 90% Coverage

4. **Build prüfen**
   ```bash
   mvn clean package
   ```

5. **Pull Request erstellen**
   - Verwenden Sie das [PR Template](.github/PULL_REQUEST_TEMPLATE.md)
   - Beschreiben Sie Ihre Änderungen klar
   - Referenzieren Sie verwandte Issues
   - Fügen Sie Screenshots hinzu (falls visuell)

6. **Review-Prozess**
   - Mindestens ein Maintainer muss zustimmen
   - CI-Tests müssen erfolgreich sein
   - Code Coverage darf nicht sinken
   - Alle Kommentare müssen addressiert werden

7. **Merge**
   - Squash-Merge für Feature-Branches
   - Rebase-Merge für Hotfixes

## Testing

### Test-Struktur

```
src/test/java/
└── com/jvault/
    ├── model/
    │   └── SecretEntryTest.java
    └── service/
        ├── CryptoUtilsTest.java
        └── VaultManagerTest.java
```

### Test-Richtlinien

- **Unit Tests:** Für jede öffentliche Methode
- **Integration Tests:** Für komplexe Workflows
- **Edge Cases:** Testen Sie Grenzfälle
- **Fehlerbehandlung:** Testen Sie Exception-Pfade

### Test-Beispiel

```java
@Test
void testEncryptDecryptWithUnicode() throws Exception {
    String plaintext = "Übung macht den Meister! äöüÄÖÜß€";
    String password = "testpass";
    byte[] salt = CryptoUtils.generateRandomBytes(16);
    
    String encrypted = CryptoUtils.encrypt(plaintext, password, salt);
    String decrypted = CryptoUtils.decrypt(encrypted, password, salt);
    
    assertEquals(plaintext, decrypted);
}
```

### Coverage-Anforderungen

- **Minimum:** 90% Zeilen-Coverage
- **Ziel:** 95%+ Coverage
- **Ausnahmen:** Main-Klasse (UI-Code)

### Tests ausführen

```bash
# Alle Tests
mvn test

# Einzelner Test
mvn test -Dtest=CryptoUtilsTest

# Mit Coverage
mvn clean test jacoco:report

# Coverage-Report öffnen
open target/site/jacoco/index.html  # macOS
xdg-open target/site/jacoco/index.html  # Linux
start target/site/jacoco/index.html  # Windows
```

## Fragen?

Bei Fragen:
- Öffnen Sie ein Issue mit Label "question"
- Kontaktieren Sie die Maintainer
- Lesen Sie die [FAQ](FAQ.md)

Vielen Dank für Ihre Beiträge! 🎉
