package com.jvault.service;

import com.jvault.model.SecretEntry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests für die VaultManager Klasse.
 */
class VaultManagerTest {

    private static final String TEST_VAULT_FILE = "vault.dat";
    private static final String TEST_BACKUP_DIR = "backups";
    private static final String TEST_PASSWORD = "testpassword123";
    
    @TempDir
    Path tempDir;
    
    private String originalUserDir;
    private VaultManager vault;

    @BeforeEach
    void setUp() {
        // Speichere Original-Verzeichnis
        originalUserDir = System.getProperty("user.dir");
        
        // Setze temporäres Verzeichnis als Arbeitsverzeichnis
        System.setProperty("user.dir", tempDir.toString());
        
        vault = new VaultManager();
    }

    @AfterEach
    void tearDown() throws IOException {
        // Stelle Original-Verzeichnis wieder her
        System.setProperty("user.dir", originalUserDir);
        
        // Bereinige Test-Dateien
        cleanupTestFiles();
    }

    private void cleanupTestFiles() throws IOException {
        Path vaultFile = tempDir.resolve(TEST_VAULT_FILE);
        if (Files.exists(vaultFile)) {
            Files.delete(vaultFile);
        }
        
        Path backupDir = tempDir.resolve(TEST_BACKUP_DIR);
        if (Files.exists(backupDir)) {
            Files.walk(backupDir)
                .sorted((p1, p2) -> -p1.compareTo(p2))
                .forEach(path -> {
                    try {
                        Files.delete(path);
                    } catch (IOException e) {
                        // Ignoriere Fehler beim Aufräumen
                    }
                });
        }
    }

    @Test
    void testUnlockCreatesNewVaultWhenFileDoesNotExist() {
        boolean result = vault.unlock(TEST_PASSWORD);
        
        assertTrue(result);
        assertTrue(vault.getSecrets().isEmpty());
    }

    @Test
    void testAddSecret() {
        vault.unlock(TEST_PASSWORD);
        vault.addSecret("GitHub", "user123", "pass456");
        
        List<SecretEntry> secrets = vault.getSecrets();
        assertEquals(1, secrets.size());
        assertEquals("GitHub", secrets.get(0).getServiceName());
        assertEquals("user123", secrets.get(0).getUsername());
        assertEquals("pass456", secrets.get(0).getPassword());
    }

    @Test
    void testAddMultipleSecrets() {
        vault.unlock(TEST_PASSWORD);
        
        vault.addSecret("GitHub", "user1", "pass1");
        vault.addSecret("Gmail", "user2", "pass2");
        vault.addSecret("Facebook", "user3", "pass3");
        
        List<SecretEntry> secrets = vault.getSecrets();
        assertEquals(3, secrets.size());
    }

    @Test
    void testVaultPersistence() throws IOException {
        // Erstelle und speichere Daten
        vault.unlock(TEST_PASSWORD);
        vault.addSecret("Service1", "User1", "Pass1");
        
        // Prüfe dass Datei existiert
        Path vaultFile = tempDir.resolve(TEST_VAULT_FILE);
        assertTrue(Files.exists(vaultFile));
        
        // Lade mit neuem VaultManager
        VaultManager vault2 = new VaultManager();
        boolean unlocked = vault2.unlock(TEST_PASSWORD);
        
        assertTrue(unlocked);
        assertEquals(1, vault2.getSecrets().size());
        assertEquals("Service1", vault2.getSecrets().get(0).getServiceName());
    }

    @Test
    void testUnlockWithWrongPassword() {
        // Erstelle Vault mit einem Passwort
        vault.unlock(TEST_PASSWORD);
        vault.addSecret("Test", "User", "Pass");
        
        // Versuche mit falschem Passwort zu entsperren
        VaultManager vault2 = new VaultManager();
        boolean result = vault2.unlock("wrongpassword");
        
        assertFalse(result);
    }

    @Test
    void testGetSecretsReturnsDefensiveCopy() {
        vault.unlock(TEST_PASSWORD);
        vault.addSecret("Service", "User", "Pass");
        
        List<SecretEntry> secrets1 = vault.getSecrets();
        List<SecretEntry> secrets2 = vault.getSecrets();
        
        assertNotSame(secrets1, secrets2);
    }

    @Test
    void testCreateBackup() {
        vault.unlock(TEST_PASSWORD);
        vault.addSecret("Service", "User", "Pass");
        
        boolean result = vault.createBackup();
        
        assertTrue(result);
        
        Path backupDir = tempDir.resolve(TEST_BACKUP_DIR);
        assertTrue(Files.exists(backupDir));
        assertTrue(Files.isDirectory(backupDir));
    }

    @Test
    void testCreateBackupWithoutVaultFile() {
        vault.unlock(TEST_PASSWORD);
        
        // Vault existiert noch nicht auf Disk (keine Secrets hinzugefügt)
        boolean result = vault.createBackup();
        
        assertFalse(result);
    }

    @Test
    void testListBackups() {
        vault.unlock(TEST_PASSWORD);
        vault.addSecret("Service", "User", "Pass");
        
        vault.createBackup();
        
        try {
            Thread.sleep(1100); // Warte kurz für unterschiedliche Zeitstempel
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        vault.createBackup();
        
        List<String> backups = vault.listBackups();
        
        assertEquals(2, backups.size());
        assertTrue(backups.get(0).startsWith("vault-backup-"));
        assertTrue(backups.get(0).endsWith(".dat"));
    }

    @Test
    void testListBackupsWhenNoBackupsExist() {
        List<String> backups = vault.listBackups();
        
        assertTrue(backups.isEmpty());
    }

    @Test
    void testRestoreBackup() throws IOException {
        vault.unlock(TEST_PASSWORD);
        vault.addSecret("Original", "User1", "Pass1");
        vault.createBackup();
        
        // Ändere Daten
        vault.addSecret("New", "User2", "Pass2");
        
        List<String> backups = vault.listBackups();
        String backupName = backups.get(0);
        
        boolean restored = vault.restoreBackup(backupName);
        
        assertTrue(restored);
        
        // Prüfe dass vault.dat existiert
        Path vaultFile = tempDir.resolve(TEST_VAULT_FILE);
        assertTrue(Files.exists(vaultFile));
    }

    @Test
    void testRestoreBackupCreatesBackupOfCurrent() {
        vault.unlock(TEST_PASSWORD);
        vault.addSecret("Original", "User1", "Pass1");
        vault.createBackup();
        
        vault.addSecret("New", "User2", "Pass2");
        
        List<String> backupsBefore = vault.listBackups();
        int countBefore = backupsBefore.size();
        
        vault.restoreBackup(backupsBefore.get(0));
        
        List<String> backupsAfter = vault.listBackups();
        
        assertTrue(backupsAfter.size() > countBefore);
    }

    @Test
    void testRestoreNonExistentBackup() {
        vault.unlock(TEST_PASSWORD);
        
        boolean result = vault.restoreBackup("nonexistent-backup.dat");
        
        assertFalse(result);
    }

    @Test
    void testUnicodeInSecrets() {
        vault.unlock(TEST_PASSWORD);
        vault.addSecret("测试服务", "用户名", "密码");
        
        VaultManager vault2 = new VaultManager();
        vault2.unlock(TEST_PASSWORD);
        
        List<SecretEntry> secrets = vault2.getSecrets();
        assertEquals("测试服务", secrets.get(0).getServiceName());
        assertEquals("用户名", secrets.get(0).getUsername());
        assertEquals("密码", secrets.get(0).getPassword());
    }

    @Test
    void testSpecialCharactersInSecrets() {
        String specialChars = "!@#$%^&*()_+-=[]{}|;':\",./<>?";
        vault.unlock(TEST_PASSWORD);
        vault.addSecret(specialChars, specialChars, specialChars);
        
        VaultManager vault2 = new VaultManager();
        vault2.unlock(TEST_PASSWORD);
        
        List<SecretEntry> secrets = vault2.getSecrets();
        assertEquals(specialChars, secrets.get(0).getServiceName());
    }

    @Test
    void testLongPassword() {
        String longPassword = "a".repeat(1000);
        vault.unlock(TEST_PASSWORD);
        vault.addSecret("Service", "User", longPassword);
        
        VaultManager vault2 = new VaultManager();
        vault2.unlock(TEST_PASSWORD);
        
        assertEquals(longPassword, vault2.getSecrets().get(0).getPassword());
    }

    @Test
    void testEmptySecrets() {
        vault.unlock(TEST_PASSWORD);
        vault.addSecret("", "", "");
        
        VaultManager vault2 = new VaultManager();
        vault2.unlock(TEST_PASSWORD);
        
        List<SecretEntry> secrets = vault2.getSecrets();
        assertEquals(1, secrets.size());
        assertEquals("", secrets.get(0).getServiceName());
    }

    @Test
    void testMultipleBackupsAreSortedNewestFirst() {
        vault.unlock(TEST_PASSWORD);
        vault.addSecret("Service", "User", "Pass");
        
        vault.createBackup();
        
        try {
            Thread.sleep(1100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        vault.createBackup();
        
        List<String> backups = vault.listBackups();
        
        assertTrue(backups.get(0).compareTo(backups.get(1)) > 0);
    }

    @Test
    void testVaultFileIsEncrypted() throws IOException {
        vault.unlock(TEST_PASSWORD);
        vault.addSecret("GitHub", "myuser", "mypassword");
        
        Path vaultFile = tempDir.resolve(TEST_VAULT_FILE);
        String content = Files.readString(vaultFile);
        
        assertFalse(content.contains("mypassword"));
        assertFalse(content.contains("GitHub"));
        assertTrue(content.contains("salt"));
        assertTrue(content.contains("content"));
    }

    @Test
    void testPasswordWithSpecialCharacters() {
        String complexPassword = "Pä$$wörd!@#123";
        vault.unlock(complexPassword);
        vault.addSecret("Service", "User", "Pass");
        
        VaultManager vault2 = new VaultManager();
        boolean result = vault2.unlock(complexPassword);
        
        assertTrue(result);
    }

    @Test
    void testManySecrets() {
        vault.unlock(TEST_PASSWORD);
        
        for (int i = 0; i < 100; i++) {
            vault.addSecret("Service" + i, "User" + i, "Pass" + i);
        }
        
        VaultManager vault2 = new VaultManager();
        vault2.unlock(TEST_PASSWORD);
        
        assertEquals(100, vault2.getSecrets().size());
    }
}
