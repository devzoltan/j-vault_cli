# J-Vault - Build & Run Kommandos

## Voraussetzungen

- JDK 17 oder höher
- Maven 3.6 oder höher

Prüfen:
```bash
java -version
mvn -version
```

## ZIP entpacken

```bash
unzip J-Vault_java_V1.0_github-ready.zip
cd J-Vault_java_V1.0
```

**Hinweis:** Das ZIP enthält einen Top-Level-Ordner `J-Vault_java_V1.0/`. Nach dem Entpacken befindet sich das Projekt im gleichnamigen Verzeichnis.

Alternativ können Sie das ZIP manuell entpacken und ins Projektverzeichnis wechseln.

## Build

Im Projektverzeichnis (dort wo pom.xml liegt):

```bash
mvn clean package
```

Resultat:
- Erstellt `target/j-vault-1.0.0.jar` (ca. 300-400 KB)
- Fat JAR mit allen Dependencies (Jackson)
- Direkt ausführbar

## Run

```bash
java -jar target/j-vault-1.0.0.jar
```

### Erste Nutzung

Beim ersten Start wird ein neuer Tresor erstellt:
1. Master-Passwort eingeben (wird für Verschlüsselung verwendet)
2. Menü erscheint
3. Passwörter hinzufügen (Option 1)
4. `vault.dat` wird automatisch erstellt und verschlüsselt

### Weitere Nutzung

Bei jedem weiteren Start:
1. Master-Passwort eingeben
2. Tresor wird entschlüsselt und geöffnet
3. Zugriff auf gespeicherte Passwörter

**Wichtig:** Das Master-Passwort NICHT vergessen! Es gibt keine Wiederherstellung.

## Menü-Optionen

```
--- MENÜ ---
1. Neues Passwort speichern
2. Alle Passwörter anzeigen
3. Passwort anzeigen
4. Backup erstellen
5. Backup wiederherstellen
6. Beenden
```

### Backup-Funktionen

**Backup erstellen (Option 4):**
- Erstellt eine Kopie von `vault.dat` im Ordner `backups/`
- Dateiname enthält Zeitstempel: `vault-backup-YYYY-MM-DD-HHMMSS.dat`
- Empfehlung: Regelmäßig Backups erstellen, besonders nach wichtigen Änderungen

**Backup wiederherstellen (Option 5):**
- Zeigt alle verfügbaren Backups (sortiert, neueste zuerst)
- Aktuelle `vault.dat` wird vor Überschreiben automatisch gesichert
- Nach Wiederherstellung: Anwendung beenden und neu starten

## Beispiel-Sitzung

```bash
$ java -jar target/j-vault-1.0.0.jar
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
Benutzername: zoltan
Passwort: gh_s3cr3t_t0k3n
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

--- MENÜ ---
1. Neues Passwort speichern
2. Alle Passwörter anzeigen
3. Passwort anzeigen
4. Backup erstellen
5. Backup wiederherstellen
6. Beenden
Auswahl: 2

--- GESPEICHERTE GEHEIMNISSE ---
1. GitHub | Benutzer: zoltan | Passwort: ******

--- MENÜ ---
1. Neues Passwort speichern
2. Alle Passwörter anzeigen
3. Passwort anzeigen
4. Backup erstellen
5. Backup wiederherstellen
6. Beenden
Auswahl: 6

Tresor wird geschlossen. Auf Wiedersehen!
```

## Entwicklung

### Projekt-Struktur

```
J-Vault_java_V1.0/
├── src/main/java/com/jvault/
│   ├── Main.java              # Haupteinstiegspunkt
│   ├── model/
│   │   └── SecretEntry.java   # Datenmodell
│   └── service/
│       ├── CryptoUtils.java   # Kryptografie-Engine
│       └── VaultManager.java  # Vault- und Backup-Verwaltung
├── pom.xml                    # Maven-Konfiguration
├── .gitignore                 # Git-Ausschlüsse
├── .editorconfig              # Editor-Konfiguration
├── LICENSE                    # MIT Lizenz
├── README.md                  # Hauptdokumentation
└── docs/architecture/TECHNICAL_DOCS.md          # Technische Details
```

### In IDE importieren

**IntelliJ IDEA:**
1. File → Open
2. Wähle `pom.xml`
3. "Open as Project"
4. Maven importiert Dependencies automatisch

**Eclipse:**
1. File → Import → Maven → Existing Maven Projects
2. Wähle Projektverzeichnis
3. Finish

**VS Code:**
1. Ordner öffnen
2. Java Extension Pack installieren (falls nicht vorhanden)
3. Maven Extension erkennt pom.xml automatisch

## Troubleshooting

### Problem: `mvn` nicht gefunden

**Lösung:** Maven installieren
- Ubuntu/Debian: `sudo apt install maven`
- macOS: `brew install maven`
- Windows: Maven von https://maven.apache.org herunterladen

### Problem: `JAVA_HOME` nicht gesetzt

**Lösung:** JDK-Pfad setzen
```bash
# Linux/macOS
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
export PATH=$JAVA_HOME/bin:$PATH

# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-17
set PATH=%JAVA_HOME%\bin;%PATH%
```

### Problem: Falsches Passwort eingegeben

**Symptom:**
```
Fehler beim Öffnen des Tresors: Falsches Passwort oder beschädigte Datei.
Zugriff verweigert. Programm wird beendet.
```

**Lösung:** Korrektes Master-Passwort eingeben (exakte Groß-/Kleinschreibung)

### Problem: vault.dat beschädigt

**Symptom:** Gleiche Fehlermeldung wie bei falschem Passwort

**Lösung:** 
1. Backup wiederherstellen (falls vorhanden) über Menüpunkt 5
2. Oder: Manuell aus `backups/` Verzeichnis kopieren
3. Sonst: Datei löschen und neu starten (alle Daten gehen verloren!)

### Problem: Verzeichnis nicht gefunden nach Entpacken

**Symptom:** `cd J-Vault_java_V1.0` funktioniert nicht

**Lösung:** Stellen Sie sicher, dass Sie im Verzeichnis sind, in dem Sie das ZIP entpackt haben. Verwenden Sie:
```bash
unzip J-Vault_java_V1.0_github-ready.zip
cd J-Vault_java_V1.0
```

## Sicherheitshinweise

- **Backup:** Erstellen Sie regelmäßig Backups (Menüpunkt 4)
- **Master-Passwort:** Wählen Sie ein starkes Passwort (12+ Zeichen)
- **Nicht vergessen:** Es gibt keine Passwort-Wiederherstellung
- **Externe Sicherung:** Kopieren Sie wichtige Backups an einen sicheren, externen Ort
- **Nur lokal:** Projekt ist für lokale Nutzung konzipiert
- **Lernprojekt:** Für Produktion etablierte Tools verwenden (KeePassXC, Bitwarden, etc.)

## Weitere Informationen

Siehe:
- `README.md` - Hauptdokumentation
- `docs/architecture/docs/architecture/TECHNICAL_DOCS.md` - Technische Details, Kryptografie-Details, Architektur
