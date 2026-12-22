package netology.ru;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ChatLoggerTest {

    @Test
    void writesToFile(@TempDir Path tempDir) throws IOException {
        Path logFile = tempDir.resolve("file.log");
        ChatLogger logger = new ChatLogger(logFile);

        logger.log("SERVER", "test message");

        String content = Files.readString(logFile);
        assertTrue(content.contains("[SERVER] test message"));
    }

    @Test
    void appendsOnEachCall(@TempDir Path tempDir) throws IOException {
        Path logFile = tempDir.resolve("file.log");
        ChatLogger logger = new ChatLogger(logFile);

        logger.log("A", "first");
        logger.log("B", "second");

        String content = Files.readString(logFile);
        assertEquals(2, content.lines().count());
        assertTrue(content.contains("first"));
        assertTrue(content.contains("second"));
    }

    @Test
    void appendsToExistingFile(@TempDir Path tempDir) throws IOException {
        Path logFile = tempDir.resolve("file.log");
        Files.writeString(logFile, "previous line\n");

        new ChatLogger(logFile).log("CLIENT", "new line");

        String content = Files.readString(logFile);
        assertTrue(content.contains("previous line"));
        assertTrue(content.contains("new line"));
        assertEquals(2, content.lines().count());
    }
}
