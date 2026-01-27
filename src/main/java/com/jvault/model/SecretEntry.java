package com.jvault.model;

import java.io.Serializable;

/**
 * Repräsentiert einen geheimen Eintrag im Tresor.
 * Beispiel: Passwort für eine Webseite oder API-Key.
 */
public class SecretEntry implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String serviceName;
    private String username;
    private String password;

    /**
     * Leerer Konstruktor für Jackson.
     */
    public SecretEntry() {
    }

    /**
     * Erstellt einen neuen Eintrag.
     * 
     * @param serviceName Name des Dienstes (z.B. "Facebook")
     * @param username Benutzername
     * @param password Passwort
     */
    public SecretEntry(String serviceName, String username, String password) {
        this.serviceName = serviceName;
        this.username = username;
        this.password = password;
    }

    @Override
    public String toString() {
        return "Service: " + serviceName + " | Benutzer: " + username + " | Passwort: ******";
    }

    // Getter und Setter
    
    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
