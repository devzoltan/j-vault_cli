package com.jvault.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jvault.model.SecretEntry;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Verwaltet die verschlüsselte Vault-Datei.
 * 
 * Dateiformat (JSON):
 * {
 *   "version": 1,
 *   "salt": "base64-encoded-salt",
 *   "content": "{\"iv\":\"...\",\"data\":\"...\"}"
 * }
 */
public class VaultManager {
    private static final String VAULT_FILE = "vault.dat";
    private static final String BACKUP_DIR = "backups";
    private static final int VAULT_VERSION = 1;

    private final Path baseDir;
    private final Path vaultPath;
    private final Path backupDirPath;
    
    private final ObjectMapper mapper = new ObjectMapper();
    private List<SecretEntry> secrets = new ArrayList<>();
    private String currentMasterPassword = null;
    private byte[] currentSalt = null;

    /**
     * Default-Konstruktor: nutzt das Verzeichnis aus der System-Property "user.dir".
     *
     * Hinweis: JUnit-Tests setzen "user.dir" auf ein @TempDir, damit keine Dateien
     * im Projekt-Root angelegt werden.
     */
    public VaultManager() {
        this(Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize());
    }

    /**
     * Konstruktor mit explizitem Basisverzeichnis.
     */
    public VaultManager(Path baseDir) {
        this.baseDir = baseDir.toAbsolutePath().normalize();
        this.vaultPath = this.baseDir.resolve(VAULT_FILE);
        this.backupDirPath = this.baseDir.resolve(BACKUP_DIR);
    }

    /**
     * Versucht, den Tresor mit dem gegebenen Passwort zu öffnen.
     * 
     * @param masterPassword Das Master-Passwort
     * @return true bei Erfolg, false bei Fehler
     */
    public boolean unlock(String masterPassword) {
        File file = vaultPath.toFile();
        
        if (!file.exists()) {
            // Neuer Tresor: Generiere zufälligen Salt
            this.secrets = new ArrayList<>();
            this.currentMasterPassword = masterPassword;
            this.currentSalt = CryptoUtils.generateRandomBytes(16);
            return true;
        }

        try {
            // Lade verschlüsselte Datei
            String fileContent = new String(Files.readAllBytes(vaultPath), StandardCharsets.UTF_8);
            
            @SuppressWarnings("unchecked")
            Map<String, Object> vaultData = mapper.readValue(fileContent, HashMap.class);
            
            // Extrahiere Salt und verschlüsselten Content
            String saltBase64 = (String) vaultData.get("salt");
            String encryptedContent = (String) vaultData.get("content");
            
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            
            // Versuche zu entschlüsseln
            String jsonContent = CryptoUtils.decrypt(encryptedContent, masterPassword, salt);
            
            // Parse JSON zu Objekten
            this.secrets = mapper.readValue(jsonContent, new TypeReference<List<SecretEntry>>(){});
            
            this.currentMasterPassword = masterPassword;
            this.currentSalt = salt;
            return true;
            
        } catch (Exception e) {
            System.err.println("Fehler beim Öffnen des Tresors: Falsches Passwort oder beschädigte Datei.");
            return false;
        }
    }

    /**
     * Fügt ein neues Geheimnis hinzu.
     */
    public void addSecret(String service, String user, String pass) {
        secrets.add(new SecretEntry(service, user, pass));
        save();
    }

    /**
     * Gibt alle gespeicherten Geheimnisse zurück.
     */
    public List<SecretEntry> getSecrets() {
        return new ArrayList<>(secrets);
    }

    /**
     * Erstellt ein Backup der aktuellen vault.dat Datei.
     * 
     * @return true bei Erfolg, false bei Fehler
     */
    public boolean createBackup() {
        File vaultFile = vaultPath.toFile();
        
        if (!vaultFile.exists()) {
            System.err.println("Fehler: Keine vault.dat Datei vorhanden.");
            return false;
        }
        
        try {
            // Backup-Verzeichnis erstellen falls nicht vorhanden
            if (!Files.exists(backupDirPath)) {
                Files.createDirectories(backupDirPath);
            }
            
            // Zeitstempel für Dateiname
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss");
            String timestamp = LocalDateTime.now().format(formatter);
            String backupFilename = String.format("vault-backup-%s.dat", timestamp);
            
            Path backupPath = backupDirPath.resolve(backupFilename);
            
            // Kopiere vault.dat ins Backup-Verzeichnis
            Files.copy(vaultFile.toPath(), backupPath, StandardCopyOption.REPLACE_EXISTING);
            
            System.out.println("[INFO] Backup erstellt: " + backupPath);
            return true;
            
        } catch (IOException e) {
            System.err.println("Fehler beim Erstellen des Backups: " + e.getMessage());
            return false;
        }
    }

    /**
     * Listet alle verfügbaren Backup-Dateien auf.
     * 
     * @return Liste der Backup-Dateinamen (sortiert, neueste zuerst)
     */
    public List<String> listBackups() {
        if (!Files.exists(backupDirPath) || !Files.isDirectory(backupDirPath)) {
            return new ArrayList<>();
        }
        
        try {
            return Files.list(backupDirPath)
                .filter(path -> path.getFileName().toString().endsWith(".dat"))
                .sorted((p1, p2) -> p2.getFileName().compareTo(p1.getFileName())) // Neueste zuerst
                .map(path -> path.getFileName().toString())
                .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Fehler beim Auflisten der Backups: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Stellt ein Backup wieder her.
     * 
     * @param backupFilename Name der Backup-Datei
     * @return true bei Erfolg, false bei Fehler
     */
    public boolean restoreBackup(String backupFilename) {
        Path backupPath = backupDirPath.resolve(backupFilename);
        
        if (!Files.exists(backupPath)) {
            System.err.println("Fehler: Backup-Datei nicht gefunden: " + backupFilename);
            return false;
        }
        
        try {
            // Sichere aktuelle vault.dat vor dem Überschreiben
            File currentVault = vaultPath.toFile();
            if (currentVault.exists()) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss");
                String timestamp = LocalDateTime.now().format(formatter);
                String tempBackup = String.format("vault-before-restore-%s.dat", timestamp);
                Path tempBackupPath = backupDirPath.resolve(tempBackup);
                
                // Stelle sicher, dass Backup-Verzeichnis existiert
                if (!Files.exists(backupDirPath)) {
                    Files.createDirectories(backupDirPath);
                }
                
                Files.copy(currentVault.toPath(), tempBackupPath, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("[INFO] Aktuelle Datei gesichert als: " + tempBackup);
            }
            
            // Kopiere Backup über aktuelle vault.dat
            Files.copy(backupPath, vaultPath, StandardCopyOption.REPLACE_EXISTING);
            
            System.out.println("[INFO] Backup wiederhergestellt: " + backupFilename);
            System.out.println("[WICHTIG] Bitte Anwendung neu starten, um das wiederhergestellte Backup zu verwenden.");
            return true;
            
        } catch (IOException e) {
            System.err.println("Fehler beim Wiederherstellen des Backups: " + e.getMessage());
            return false;
        }
    }

    /**
     * Speichert den Tresor verschlüsselt.
     */
    private void save() {
        if (currentMasterPassword == null || currentSalt == null) {
            System.err.println("Fehler: Tresor wurde nicht korrekt entsperrt.");
            return;
        }
        
        try {
            // Konvertiere Liste zu JSON
            String jsonContent = mapper.writeValueAsString(secrets);
            
            // Verschlüssele
            String encryptedContent = CryptoUtils.encrypt(jsonContent, currentMasterPassword, currentSalt);
            
            // Erstelle Vault-Wrapper
            Map<String, Object> vaultData = new HashMap<>();
            vaultData.put("version", VAULT_VERSION);
            vaultData.put("salt", Base64.getEncoder().encodeToString(currentSalt));
            vaultData.put("content", encryptedContent);
            
            // Schreibe in Datei
            String fileContent = mapper.writeValueAsString(vaultData);
            Files.write(vaultPath, fileContent.getBytes(StandardCharsets.UTF_8));
            
            System.out.println("[INFO] Tresor gespeichert.");
            
        } catch (Exception e) {
            System.err.println("Fehler beim Speichern des Tresors: " + e.getMessage());
        }
    }
}
