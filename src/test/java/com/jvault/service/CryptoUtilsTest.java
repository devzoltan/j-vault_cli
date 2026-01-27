package com.jvault.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests für die CryptoUtils Klasse.
 */
class CryptoUtilsTest {

    @Test
    void testGenerateRandomBytes() {
        byte[] bytes1 = CryptoUtils.generateRandomBytes(16);
        byte[] bytes2 = CryptoUtils.generateRandomBytes(16);

        assertNotNull(bytes1);
        assertNotNull(bytes2);
        assertEquals(16, bytes1.length);
        assertEquals(16, bytes2.length);
        assertFalse(java.util.Arrays.equals(bytes1, bytes2), "Zufallsbytes sollten unterschiedlich sein");
    }

    @ParameterizedTest
    @ValueSource(ints = { 1, 8, 12, 16, 32, 64, 128, 256 })
    void testGenerateRandomBytesVariousLengths(int length) {
        byte[] bytes = CryptoUtils.generateRandomBytes(length);
        assertNotNull(bytes);
        assertEquals(length, bytes.length);
    }

    @Test
    void testGenerateRandomBytesZeroLength() {
        byte[] bytes = CryptoUtils.generateRandomBytes(0);
        assertNotNull(bytes);
        assertEquals(0, bytes.length);
    }

    @Test
    void testEncryptDecryptSimpleText() throws Exception {
        String plaintext = "Hello World";
        String password = "testpassword";
        byte[] salt = CryptoUtils.generateRandomBytes(16);

        String encrypted = CryptoUtils.encrypt(plaintext, password, salt);
        String decrypted = CryptoUtils.decrypt(encrypted, password, salt);

        assertEquals(plaintext, decrypted);
    }

    @Test
    void testEncryptDecryptEmptyString() throws Exception {
        String plaintext = "";
        String password = "testpassword";
        byte[] salt = CryptoUtils.generateRandomBytes(16);

        String encrypted = CryptoUtils.encrypt(plaintext, password, salt);
        String decrypted = CryptoUtils.decrypt(encrypted, password, salt);

        assertEquals(plaintext, decrypted);
    }

    @Test
    void testEncryptDecryptUnicodeText() throws Exception {
        String plaintext = "Hëllö Wörld! 你好世界 🌍";
        String password = "testpassword";
        byte[] salt = CryptoUtils.generateRandomBytes(16);

        String encrypted = CryptoUtils.encrypt(plaintext, password, salt);
        String decrypted = CryptoUtils.decrypt(encrypted, password, salt);

        assertEquals(plaintext, decrypted);
    }

    @Test
    void testEncryptDecryptLongText() throws Exception {
        String plaintext = "A".repeat(10000);
        String password = "testpassword";
        byte[] salt = CryptoUtils.generateRandomBytes(16);

        String encrypted = CryptoUtils.encrypt(plaintext, password, salt);
        String decrypted = CryptoUtils.decrypt(encrypted, password, salt);

        assertEquals(plaintext, decrypted);
    }

    @Test
    void testEncryptDecryptSpecialCharacters() throws Exception {
        String plaintext = "!@#$%^&*()_+-=[]{}|;':\",./<>?`~";
        String password = "testpassword";
        byte[] salt = CryptoUtils.generateRandomBytes(16);

        String encrypted = CryptoUtils.encrypt(plaintext, password, salt);
        String decrypted = CryptoUtils.decrypt(encrypted, password, salt);

        assertEquals(plaintext, decrypted);
    }

    @Test
    void testEncryptDecryptWithDifferentPasswords() throws Exception {
        String plaintext = "Secret Message";
        String password1 = "password1";
        String password2 = "password2";
        byte[] salt = CryptoUtils.generateRandomBytes(16);

        String encrypted = CryptoUtils.encrypt(plaintext, password1, salt);

        assertThrows(Exception.class, () -> CryptoUtils.decrypt(encrypted, password2, salt));
    }

    @Test
    void testEncryptDecryptWithDifferentSalts() throws Exception {
        String plaintext = "Secret Message";
        String password = "testpassword";
        byte[] salt1 = CryptoUtils.generateRandomBytes(16);
        byte[] salt2 = CryptoUtils.generateRandomBytes(16);

        String encrypted = CryptoUtils.encrypt(plaintext, password, salt1);

        assertThrows(Exception.class, () -> CryptoUtils.decrypt(encrypted, password, salt2));
    }

    @Test
    void testEncryptProducesValidJson() throws Exception {
        String plaintext = "Test";
        String password = "testpassword";
        byte[] salt = CryptoUtils.generateRandomBytes(16);

        String encrypted = CryptoUtils.encrypt(plaintext, password, salt);

        assertTrue(encrypted.contains("\"iv\""));
        assertTrue(encrypted.contains("\"data\""));
    }

    @Test
    void testEncryptProducesDifferentOutputsWithSameInput() throws Exception {
        String plaintext = "Same Text";
        String password = "testpassword";
        byte[] salt = CryptoUtils.generateRandomBytes(16);

        String encrypted1 = CryptoUtils.encrypt(plaintext, password, salt);
        String encrypted2 = CryptoUtils.encrypt(plaintext, password, salt);

        assertNotEquals(encrypted1, encrypted2, "Verschlüsselungen sollten wegen zufälliger IVs unterschiedlich sein");
    }

    @Test
    void testEncryptedDataIsBase64() throws Exception {
        String plaintext = "Test";
        String password = "testpassword";
        byte[] salt = CryptoUtils.generateRandomBytes(16);

        String encrypted = CryptoUtils.encrypt(plaintext, password, salt);

        assertDoesNotThrow(() -> {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            @SuppressWarnings("unchecked")
            java.util.Map<String, String> data = mapper.readValue(encrypted, java.util.HashMap.class);
            Base64.getDecoder().decode(data.get("iv"));
            Base64.getDecoder().decode(data.get("data"));
        });
    }

    @Test
    void testDecryptInvalidJson() {
        String password = "testpassword";
        byte[] salt = CryptoUtils.generateRandomBytes(16);
        String invalidJson = "not a json";

        assertThrows(Exception.class, () -> CryptoUtils.decrypt(invalidJson, password, salt));
    }

    @Test
    void testDecryptMissingIv() {
        String password = "testpassword";
        byte[] salt = CryptoUtils.generateRandomBytes(16);
        String jsonWithoutIv = "{\"data\":\"dGVzdA==\"}";

        assertThrows(Exception.class, () -> CryptoUtils.decrypt(jsonWithoutIv, password, salt));
    }

    @Test
    void testDecryptMissingData() {
        String password = "testpassword";
        byte[] salt = CryptoUtils.generateRandomBytes(16);
        String jsonWithoutData = "{\"iv\":\"dGVzdA==\"}";

        assertThrows(Exception.class, () -> CryptoUtils.decrypt(jsonWithoutData, password, salt));
    }

    @Test
    void testDecryptInvalidBase64() {
        String password = "testpassword";
        byte[] salt = CryptoUtils.generateRandomBytes(16);
        String jsonWithInvalidBase64 = "{\"iv\":\"not-base64!!!\",\"data\":\"also-not-base64!!!\"}";

        assertThrows(Exception.class, () -> CryptoUtils.decrypt(jsonWithInvalidBase64, password, salt));
    }

    @Test
    void testEncryptDecryptWithUmlautsAndSpecialChars() throws Exception {
        String plaintext = "Übung macht den Meister! äöüÄÖÜß€@";
        String password = "Pässwörd123";
        byte[] salt = CryptoUtils.generateRandomBytes(16);

        String encrypted = CryptoUtils.encrypt(plaintext, password, salt);
        String decrypted = CryptoUtils.decrypt(encrypted, password, salt);

        assertEquals(plaintext, decrypted);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "simple",
            "with spaces",
            "with\nnewlines\nand\ttabs",
            "with special chars: !@#$%^&*()",
            "with unicode: 你好世界",
            "with emojis: 🔐🔒🗝️"
    })
    void testEncryptDecryptVariousPlaintexts(String plaintext) throws Exception {
        String password = "testpassword";
        byte[] salt = CryptoUtils.generateRandomBytes(16);

        String encrypted = CryptoUtils.encrypt(plaintext, password, salt);
        String decrypted = CryptoUtils.decrypt(encrypted, password, salt);

        assertEquals(plaintext, decrypted);
    }

    @Test
    void testSaltLengthMatters() throws Exception {
        String plaintext = "Test";
        String password = "testpassword";
        byte[] salt16 = CryptoUtils.generateRandomBytes(16);
        byte[] salt32 = CryptoUtils.generateRandomBytes(32);

        String encrypted16 = CryptoUtils.encrypt(plaintext, password, salt16);

        assertThrows(Exception.class, () -> CryptoUtils.decrypt(encrypted16, password, salt32));
    }

    @Test
    void testPasswordIsRequired() {
        String plaintext = "Test";
        byte[] salt = CryptoUtils.generateRandomBytes(16);

        assertThrows(Exception.class, () -> CryptoUtils.encrypt(plaintext, null, salt));
        assertThrows(Exception.class, () -> CryptoUtils.encrypt(plaintext, "", salt));
    }

    @Test
    void testEncrypt_requiresSalt() {
        assertThrows(IllegalArgumentException.class, () -> CryptoUtils.encrypt("data", "testpassword", new byte[0]));
    }

    @Test
    void testEncrypt_requiresPlaintext() {
        assertThrows(IllegalArgumentException.class,
                () -> CryptoUtils.encrypt(null, "testpassword", CryptoUtils.generateRandomBytes(16)));
    }

    @Test
    void testDecrypt_requiresEncryptedJson() {
        assertThrows(IllegalArgumentException.class,
                () -> CryptoUtils.decrypt("   ", "testpassword", CryptoUtils.generateRandomBytes(16)));
    }

    @Test
    void testJsonStructure() throws Exception {
        String plaintext = "Test";
        String password = "testpassword";
        byte[] salt = CryptoUtils.generateRandomBytes(16);

        String encrypted = CryptoUtils.encrypt(plaintext, password, salt);

        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        @SuppressWarnings("unchecked")
        java.util.Map<String, String> data = mapper.readValue(encrypted, java.util.HashMap.class);

        assertEquals(2, data.size());
        assertTrue(data.containsKey("iv"));
        assertTrue(data.containsKey("data"));
    }
}
