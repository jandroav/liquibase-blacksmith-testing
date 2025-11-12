package com.liquibase.demo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("App Tests")
class AppTest {

    @Test
    @DisplayName("Should return correct message")
    void testGetMessage() {
        String message = App.getMessage();
        assertNotNull(message, "Message should not be null");
        assertTrue(message.contains("Liquibase"), "Message should contain 'Liquibase'");
        assertTrue(message.contains("Blacksmith"), "Message should contain 'Blacksmith'");
    }

    @Test
    @DisplayName("Should capitalize message correctly")
    void testMessageCapitalization() {
        String message = App.getMessage();
        assertTrue(Character.isUpperCase(message.charAt(0)),
            "Message should start with uppercase letter");
    }

    @Test
    @DisplayName("Basic sanity test")
    void testBasicFunctionality() {
        assertDoesNotThrow(() -> App.main(new String[]{}),
            "Main method should execute without throwing exceptions");
    }
}
