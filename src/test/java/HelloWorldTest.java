import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HelloWorldTest {

    @Test
    void messageIsExpectedGreeting() {
        assertEquals("Hello, World Subbu!", HelloWorld.getMessage());
    }

    @Test
    void messageIsNotBlank() {
        String message = HelloWorld.getMessage();
        assertNotNull(message);
        assertFalse(message.isBlank());
    }

    @Test
    void messageStartsWithHello() {
        assertTrue(HelloWorld.getMessage().startsWith("Hello"));
    }

    @Test
    void mainRunsWithoutError() {
        assertDoesNotThrow(() -> HelloWorld.main(new String[0]));
    }
}
