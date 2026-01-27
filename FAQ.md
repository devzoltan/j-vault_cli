# FAQ - Häufig gestellte Fragen

## Allgemein

### Was ist J-Vault?
J-Vault ist ein lokaler, verschlüsselter Passwort-Manager für die Kommandozeile. Es handelt sich um ein Lernprojekt, das die Implementierung eines einfachen verschlüsselten Datenspeichers in Java demonstriert.

### Ist J-Vault produktionsreif?
Nein. J-Vault ist ein Übungsprojekt und sollte **nicht** für produktive Zwecke verwendet werden. Für den echten Einsatz verwenden Sie etablierte Passwort-Manager wie KeePassXC, Bitwarden oder 1Password.

### Welche Java-Version benötige ich?
J-Vault benötigt mindestens JDK 17. Getestet wird mit Java 17 und Java 21.

### Auf welchen Betriebssystemen läuft J-Vault?
J-Vault wurde auf Linux, Windows und macOS getestet und funktioniert auf allen Plattformen, die Java 17+ unterstützen.

## Installation & Verwendung

### Wie installiere ich J-Vault?
1. Laden Sie das Repository herunter
2. Führen Sie `mvn clean package` aus
3. Starten Sie die JAR-Datei mit `java -jar target/j-vault-1.0.0.jar`

Detaillierte Anweisungen finden Sie im [README](README.md).

### Wo werden meine Daten gespeichert?
Alle Daten werden in der Datei `vault.dat` im selben Verzeichnis gespeichert, von dem aus Sie J-Vault starten. Backups werden im Unterordner `backups/` erstellt.

### Kann ich J-Vault ohne Maven verwenden?
Ja, nach dem Build können Sie die generierte JAR-Datei (`j-vault-1.0.0.jar`) kopieren und überall verwenden, wo Java 17+ verfügbar ist. Maven wird nur für den Build-Prozess benötigt.

### Wie erstelle ich ein Backup?
Wählen Sie im Hauptmenü Option 4 "Backup erstellen". Das Backup wird mit Zeitstempel im Ordner `backups/` gespeichert.

## Sicherheit

### Wie sicher ist J-Vault?
J-Vault verwendet moderne Kryptografie (AES-256-GCM, PBKDF2), ist aber **nicht** für produktive Nutzung geeignet, da:
- Der Code nicht professionell auditiert wurde
- Keine Zwei-Faktor-Authentifizierung vorhanden ist
- Kein Schutz vor Keyloggern besteht
- Begrenzte Funktionen (z.B. keine Update/Delete-Operationen)

### Welche Verschlüsselung wird verwendet?
- **Algorithmus:** AES-256-GCM (Authenticated Encryption)
- **Key Derivation:** PBKDF2-HMAC-SHA256 mit 100.000 Iterationen
- **IV-Länge:** 12 Bytes (zufällig pro Verschlüsselung)
- **Salt-Länge:** 16 Bytes (zufällig pro Tresor)

### Was passiert, wenn ich mein Master-Passwort vergesse?
Die Daten sind **unwiederbringlich verloren**. Es gibt keine Möglichkeit, das Passwort zurückzusetzen oder die Daten ohne das korrekte Master-Passwort zu entschlüsseln.

### Kann jemand meine vault.dat-Datei entschlüsseln?
Ohne das korrekte Master-Passwort ist die Entschlüsselung praktisch unmöglich (vorausgesetzt, ein starkes Passwort wurde gewählt). Die verwendete AES-256-GCM-Verschlüsselung gilt als sehr sicher.

### Sollte ich die vault.dat-Datei in Git versionieren?
**Nein!** Die `vault.dat` steht bereits in `.gitignore` und sollte niemals ins Repository committed werden. Bewahren Sie Backups an einem sicheren, externen Ort auf.

## Fehlerbehebung

### Die Anwendung startet nicht
Prüfen Sie:
1. Java-Version: `java -version` sollte 17 oder höher zeigen
2. JAR-Datei wurde korrekt gebaut: `mvn clean package`
3. Ausreichende Dateiberechtigungen im Verzeichnis

### "Zugriff verweigert" beim Entsperren
Dies bedeutet, dass das eingegebene Master-Passwort falsch ist oder die `vault.dat`-Datei beschädigt wurde. Wenn Sie ein Backup haben, können Sie es mit Option 5 wiederherstellen.

### Tests schlagen fehl
1. Stellen Sie sicher, dass Java 17+ installiert ist
2. Führen Sie `mvn clean` vor `mvn test` aus
3. Prüfen Sie, ob alle Dependencies heruntergeladen wurden

### vault.dat wird nicht erstellt
Die Datei wird erst erstellt, wenn Sie das erste Mal ein Passwort speichern (Option 1 im Menü). Allein das Entsperren erstellt noch keine Datei.

## Entwicklung

### Kann ich zum Projekt beitragen?
Ja! Bitte lesen Sie [CONTRIBUTING.md](CONTRIBUTING.md) für Details zum Beitragsprozess.

### Wie führe ich Tests aus?
```bash
mvn test
```

Für Code Coverage:
```bash
mvn test jacoco:report
```

Der Coverage-Report ist dann unter `target/site/jacoco/index.html` verfügbar.

### Wie baue ich das Projekt?
```bash
mvn clean package
```

Dies erstellt eine ausführbare JAR-Datei in `target/j-vault-1.0.0.jar`.

### Welche Coding-Standards werden verwendet?
- Java 17 Features
- UTF-8 Encoding
- Deutsche Kommentare und Dokumentation
- JUnit 5 für Tests
- 90%+ Code Coverage angestrebt

## Technische Details

### Warum GCM statt CBC?
GCM (Galois/Counter Mode) bietet Authenticated Encryption, d.h. es schützt gleichzeitig gegen unbefugte Entschlüsselung und Manipulation. Dies ist sicherer als CBC, das separate Authentifizierung benötigt.

### Warum PBKDF2 statt Argon2?
PBKDF2 ist in der Java Standard Library enthalten und für ein Lernprojekt ausreichend. Argon2 wäre für produktive Systeme vorzuziehen.

### Wie funktioniert das Backup-System?
Backups sind einfache Kopien der `vault.dat`-Datei mit Zeitstempel. Beim Wiederherstellen wird die aktuelle Datei automatisch gesichert, bevor sie überschrieben wird.

### Kann ich mehrere Tresore verwenden?
Aktuell unterstützt J-Vault nur einen Tresor (`vault.dat`). Sie können aber mehrere Instanzen in verschiedenen Verzeichnissen ausführen.

## Weitere Fragen?

Falls Ihre Frage hier nicht beantwortet wurde, öffnen Sie bitte ein [Issue auf GitHub](https://github.com/devzoltan/J-Vault_java_V1.0/issues) mit dem Label "question".
