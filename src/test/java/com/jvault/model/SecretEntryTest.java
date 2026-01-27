package com.jvault.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests für die SecretEntry Klasse.
 */
class SecretEntryTest {

    @Test
    void testEmptyConstructor() {
        SecretEntry entry = new SecretEntry();
        assertNotNull(entry);
        assertNull(entry.getServiceName());
        assertNull(entry.getUsername());
        assertNull(entry.getPassword());
    }

    @Test
    void testParameterizedConstructor() {
        SecretEntry entry = new SecretEntry("GitHub", "user123", "pass456");
        
        assertEquals("GitHub", entry.getServiceName());
        assertEquals("user123", entry.getUsername());
        assertEquals("pass456", entry.getPassword());
    }

    @Test
    void testSettersAndGetters() {
        SecretEntry entry = new SecretEntry();
        
        entry.setServiceName("Gmail");
        entry.setUsername("test@example.com");
        entry.setPassword("secure123");
        
        assertEquals("Gmail", entry.getServiceName());
        assertEquals("test@example.com", entry.getUsername());
        assertEquals("secure123", entry.getPassword());
    }

    @Test
    void testToString() {
        SecretEntry entry = new SecretEntry("Facebook", "myuser", "mypassword");
        String result = entry.toString();
        
        assertTrue(result.contains("Facebook"));
        assertTrue(result.contains("myuser"));
        assertTrue(result.contains("******"));
        assertFalse(result.contains("mypassword"));
    }

    @Test
    void testToStringWithNullValues() {
        SecretEntry entry = new SecretEntry(null, null, null);
        String result = entry.toString();
        
        assertTrue(result.contains("null"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "test", "very-long-service-name-with-special-chars-123!@#"})
    void testServiceNameVariety(String serviceName) {
        SecretEntry entry = new SecretEntry();
        entry.setServiceName(serviceName);
        assertEquals(serviceName, entry.getServiceName());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "user@example.com", "user123", "complex.user+tag@domain.co.uk"})
    void testUsernameVariety(String username) {
        SecretEntry entry = new SecretEntry();
        entry.setUsername(username);
        assertEquals(username, entry.getUsername());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "123", "simple", "C0mpl3x!P@ssw0rd", "unicode-ö-ä-ü-ß-€"})
    void testPasswordVariety(String password) {
        SecretEntry entry = new SecretEntry();
        entry.setPassword(password);
        assertEquals(password, entry.getPassword());
    }

    @Test
    void testUnicodeSupport() {
        String service = "測試服務";
        String username = "用戶名";
        String password = "密碼123";
        
        SecretEntry entry = new SecretEntry(service, username, password);
        
        assertEquals(service, entry.getServiceName());
        assertEquals(username, entry.getUsername());
        assertEquals(password, entry.getPassword());
    }

    @Test
    void testSpecialCharactersInServiceName() {
        String service = "Test!@#$%^&*()_+-=[]{}|;':\",./<>?";
        SecretEntry entry = new SecretEntry(service, "user", "pass");
        assertEquals(service, entry.getServiceName());
    }

    @Test
    void testVeryLongPassword() {
        String longPassword = "a".repeat(1000);
        SecretEntry entry = new SecretEntry("Service", "User", longPassword);
        assertEquals(longPassword, entry.getPassword());
    }

    @Test
    void testMutability() {
        SecretEntry entry = new SecretEntry("Service1", "User1", "Pass1");
        
        entry.setServiceName("Service2");
        entry.setUsername("User2");
        entry.setPassword("Pass2");
        
        assertEquals("Service2", entry.getServiceName());
        assertEquals("User2", entry.getUsername());
        assertEquals("Pass2", entry.getPassword());
    }

    @Test
    void testToStringDoesNotExposePassword() {
        String sensitivePassword = "VerySecret123!@#";
        SecretEntry entry = new SecretEntry("Service", "User", sensitivePassword);
        
        String toString = entry.toString();
        assertFalse(toString.contains(sensitivePassword));
        assertTrue(toString.contains("******"));
    }

    @Test
    void testEmptyStringsAreAllowed() {
        SecretEntry entry = new SecretEntry("", "", "");
        
        assertEquals("", entry.getServiceName());
        assertEquals("", entry.getUsername());
        assertEquals("", entry.getPassword());
    }

    @Test
    void testWhitespaceOnlyStrings() {
        SecretEntry entry = new SecretEntry("   ", "\t\t", "\n\n");
        
        assertEquals("   ", entry.getServiceName());
        assertEquals("\t\t", entry.getUsername());
        assertEquals("\n\n", entry.getPassword());
    }
}
