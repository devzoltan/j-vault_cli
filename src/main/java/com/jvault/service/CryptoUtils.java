package com.jvault.service;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Kryptografie-Engine für AES-256-GCM Verschlüsselung.
 * 
 * Verwendet:
 * - AES-256 im GCM-Modus (Authenticated Encryption)
 * - PBKDF2-HMAC-SHA256 für Key Derivation
 * - Zufällige IVs (12 Bytes) pro Verschlüsselung
 * - Zufälligen Salt (16 Bytes) pro Tresor
 * - 100.000 PBKDF2 Iterationen
 */
public class CryptoUtils {

    private static final String ALGORITHM = "AES";
    private static final String CIPHER_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;
    private static final int GCM_IV_LENGTH = 12;
    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH = 256;
    private static final int PBKDF2_ITERATIONS = 100000;

    private static final ObjectMapper mapper = new ObjectMapper();

    private static void requireNonBlankPassword(String masterPassword) {
        if (masterPassword == null || masterPassword.isBlank()) {
            throw new IllegalArgumentException("masterPassword must not be null or blank");
        }
    }

    private static void requireSalt(byte[] salt) {
        if (salt == null || salt.length == 0) {
            throw new IllegalArgumentException("salt must not be null or empty");
        }
    }

    private static void requirePlaintext(String plaintext) {
        if (plaintext == null) {
            throw new IllegalArgumentException("plaintext must not be null");
        }
    }

    private static void requireEncryptedJson(String encryptedJson) {
        if (encryptedJson == null || encryptedJson.isBlank()) {
            throw new IllegalArgumentException("encryptedJson must not be null or blank");
        }
    }

    /**
     * Verschlüsselt Daten mit einem neuen zufälligen IV.
     * 
     * @param plaintext Klartext
     * @param masterPassword Master-Passwort
     * @param salt Salt für Key Derivation
     * @return JSON-String mit Format: {"iv": "base64", "data": "base64"}
     */
    public static String encrypt(String plaintext, String masterPassword, byte[] salt) throws Exception {
        requirePlaintext(plaintext);
        requireNonBlankPassword(masterPassword);
        requireSalt(salt);

        SecretKey key = deriveKey(masterPassword, salt);
        
        byte[] iv = generateRandomBytes(GCM_IV_LENGTH);
        
        Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, gcmSpec);
        
        byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
        
        Map<String, String> result = new HashMap<>();
        result.put("iv", Base64.getEncoder().encodeToString(iv));
        result.put("data", Base64.getEncoder().encodeToString(ciphertext));
        
        return mapper.writeValueAsString(result);
    }

    /**
     * Entschlüsselt Daten.
     * 
     * @param encryptedJson JSON mit iv und data
     * @param masterPassword Master-Passwort
     * @param salt Salt für Key Derivation
     * @return Entschlüsselter Klartext
     */
    @SuppressWarnings("unchecked")
    public static String decrypt(String encryptedJson, String masterPassword, byte[] salt) throws Exception {
        requireEncryptedJson(encryptedJson);
        requireNonBlankPassword(masterPassword);
        requireSalt(salt);

        Map<String, String> data = mapper.readValue(encryptedJson, HashMap.class);

        if (data == null || !data.containsKey("iv") || !data.containsKey("data")) {
            throw new IllegalArgumentException("encryptedJson must contain keys 'iv' and 'data'");
        }
        
        byte[] iv = Base64.getDecoder().decode(data.get("iv"));
        byte[] ciphertext = Base64.getDecoder().decode(data.get("data"));
        
        SecretKey key = deriveKey(masterPassword, salt);
        
        Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, gcmSpec);
        
        byte[] plaintext = cipher.doFinal(ciphertext);
        
        return new String(plaintext, StandardCharsets.UTF_8);
    }

    /**
     * Leitet aus dem Passwort einen kryptografischen Schlüssel ab.
     */
    private static SecretKey deriveKey(String password, byte[] salt) throws Exception {
        requireNonBlankPassword(password);
        requireSalt(salt);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH);
        SecretKey tmp = factory.generateSecret(spec);
        return new SecretKeySpec(tmp.getEncoded(), ALGORITHM);
    }

    /**
     * Generiert kryptografisch sichere Zufallsbytes.
     */
    public static byte[] generateRandomBytes(int length) {
        byte[] bytes = new byte[length];
        new SecureRandom().nextBytes(bytes);
        return bytes;
    }
}
