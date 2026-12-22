package netology.ru;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;

public class ChatClient {
    public static void main(String[] args) throws IOException {
        Settings settings = new Settings(Paths.get("settings.txt"));
        ChatLogger logger = new ChatLogger(Paths.get("file.log"));

        try (Socket socket = new Socket(settings.getHost(), settings.getPort());
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedReader console = new BufferedReader(
                     new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            System.out.print("Введите имя: ");
            String username = console.readLine().trim();
            if (username.isEmpty()) username = "Anonymous";

            out.println(Protocol.joinMessage(username));
            logger.log("CLIENT", "Подключение к " + settings.getHost() + ":" + settings.getPort()
                    + " как " + username);

            Thread reader = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        if (Protocol.isMessage(line)) {
                            String msg = Protocol.extractMessage(line);
                            System.out.println(msg);
                            logger.log("CLIENT", "Получено: " + msg);
                        } else if (Protocol.isServer(line)) {
                            String msg = Protocol.extractServer(line);
                            System.out.println("[SERVER] " + msg);
                            logger.log("CLIENT", "Система: " + msg);
                        }
                    }
                } catch (IOException ignored) {
                    System.out.println("Соединение закрыто.");
                }
            });
            reader.setDaemon(true);
            reader.start();

            String input;
            while ((input = console.readLine()) != null) {
                if (Protocol.isExit(input)) {
                    out.println(Protocol.EXIT_CMD);
                    logger.log("CLIENT", "Выход из чата");
                    break;
                }
                out.println(Protocol.chatMessage(input));
                logger.log("CLIENT", "Отправлено: " + input);
            }
        }
        System.exit(0);
    }
}