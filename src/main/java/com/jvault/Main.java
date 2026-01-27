package com.jvault;

import com.jvault.model.SecretEntry;
import com.jvault.service.VaultManager;

import java.util.List;
import java.util.Scanner;

/**
 * Haupteinstiegspunkt der J-Vault Anwendung.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        VaultManager vault = new VaultManager();

        System.out.println("=== J-Vault v1.0.0 - Passwort-Tresor ===");
        System.out.print("Bitte Master-Passwort eingeben (zum Öffnen oder Erstellen): ");
        String masterPass = scanner.nextLine();

        if (!vault.unlock(masterPass)) {
            System.out.println("Zugriff verweigert. Programm wird beendet.");
            scanner.close();
            return;
        }

        System.out.println("Tresor erfolgreich geöffnet!");

        while (true) {
            System.out.println("\n--- MENÜ ---");
            System.out.println("1. Neues Passwort speichern");
            System.out.println("2. Alle Passwörter anzeigen");
            System.out.println("3. Passwort anzeigen");
            System.out.println("4. Backup erstellen");
            System.out.println("5. Backup wiederherstellen");
            System.out.println("6. Beenden");
            System.out.print("Auswahl: ");

            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                System.out.print("Dienst (z.B. Facebook): ");
                String service = scanner.nextLine();
                System.out.print("Benutzername: ");
                String user = scanner.nextLine();
                System.out.print("Passwort: ");
                String pass = scanner.nextLine();

                vault.addSecret(service, user, pass);
                System.out.println("Eintrag gespeichert!");

            } else if (choice.equals("2")) {
                System.out.println("\n--- GESPEICHERTE GEHEIMNISSE ---");
                if (vault.getSecrets().isEmpty()) {
                    System.out.println("(Keine Einträge vorhanden)");
                } else {
                    for (int i = 0; i < vault.getSecrets().size(); i++) {
                        SecretEntry entry = vault.getSecrets().get(i);
                        System.out.printf("%d. %s | Benutzer: %s | Passwort: ******%n", 
                            i + 1, entry.getServiceName(), entry.getUsername());
                    }
                }

            } else if (choice.equals("3")) {
                System.out.print("Nummer des Eintrags: ");
                String indexStr = scanner.nextLine();
                
                try {
                    int index = Integer.parseInt(indexStr) - 1;
                    
                    if (index >= 0 && index < vault.getSecrets().size()) {
                        SecretEntry entry = vault.getSecrets().get(index);
                        System.out.println("\n--- PASSWORT ANZEIGEN ---");
                        System.out.println("Dienst: " + entry.getServiceName());
                        System.out.println("Benutzer: " + entry.getUsername());
                        System.out.println("Passwort: " + entry.getPassword());
                    } else {
                        System.out.println("Ungültige Nummer.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Bitte eine gültige Nummer eingeben.");
                }

            } else if (choice.equals("4")) {
                System.out.println("\n--- BACKUP ERSTELLEN ---");
                if (vault.createBackup()) {
                    System.out.println("Backup wurde erfolgreich erstellt.");
                } else {
                    System.out.println("Backup konnte nicht erstellt werden.");
                }

            } else if (choice.equals("5")) {
                System.out.println("\n--- BACKUP WIEDERHERSTELLEN ---");
                
                List<String> backups = vault.listBackups();
                
                if (backups.isEmpty()) {
                    System.out.println("Keine Backups verfügbar.");
                } else {
                    System.out.println("Verfügbare Backups:");
                    for (int i = 0; i < backups.size(); i++) {
                        System.out.printf("%d. %s%n", i + 1, backups.get(i));
                    }
                    
                    System.out.print("\nNummer des Backups (oder 0 zum Abbrechen): ");
                    String backupChoice = scanner.nextLine();
                    
                    try {
                        int backupIndex = Integer.parseInt(backupChoice) - 1;
                        
                        if (backupIndex == -1) {
                            System.out.println("Abgebrochen.");
                        } else if (backupIndex >= 0 && backupIndex < backups.size()) {
                            String selectedBackup = backups.get(backupIndex);
                            
                            System.out.println("\nWARNUNG: Dies wird die aktuelle vault.dat überschreiben!");
                            System.out.println("Die aktuelle Datei wird vor dem Überschreiben gesichert.");
                            System.out.print("Fortfahren? (j/n): ");
                            String confirm = scanner.nextLine().toLowerCase();
                            
                            if (confirm.equals("j") || confirm.equals("ja")) {
                                if (vault.restoreBackup(selectedBackup)) {
                                    System.out.println("\nBackup wurde wiederhergestellt.");
                                    System.out.println("WICHTIG: Beenden Sie die Anwendung jetzt und starten Sie neu!");
                                } else {
                                    System.out.println("Backup konnte nicht wiederhergestellt werden.");
                                }
                            } else {
                                System.out.println("Abgebrochen.");
                            }
                        } else {
                            System.out.println("Ungültige Nummer.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Bitte eine gültige Nummer eingeben.");
                    }
                }

            } else if (choice.equals("6")) {
                System.out.println("Tresor wird geschlossen. Auf Wiedersehen!");
                break;
                
            } else {
                System.out.println("Ungültige Eingabe.");
            }
        }
        scanner.close();
    }
}
