package netology.ru;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SettingsTest {

    @Test
    void readsPortAndHost(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("settings.txt");
        Files.writeString(file, "port=9999\nhost=example.com\n");

        Settings s = new Settings(file);
        assertEquals(9999, s.getPort());
        assertEquals("example.com", s.getHost());
    }

    @Test
    void usesDefaultsWhenMissing(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("empty.txt");
        Files.writeString(file, "");

        Settings s = new Settings(file);
        assertEquals(12345, s.getPort());
        assertEquals("localhost", s.getHost());
    }
}
