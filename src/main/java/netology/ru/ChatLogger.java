package netology.ru;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ChatLogger {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final Path file;
    private final Object lock = new Object();

    public ChatLogger() {
        this(Paths.get("file.log"));
    }

    public ChatLogger(Path file) {
        this.file = file;
    }

    public void log(String type, String message) {
        synchronized (lock) {
            String line = LocalDateTime.now().format(FMT) + " [" + type + "] " + message;
            try {
                Files.writeString(file, line + System.lineSeparator(),
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}