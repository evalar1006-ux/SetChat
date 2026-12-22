package netology.ru;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;

public class ChatServer {
    private final int port;
    private final ChatLogger logger;
    private final List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private ServerSocket serverSocket;
    private volatile boolean running = true;

    public ChatServer(int port, ChatLogger logger) {
        this.port = port;
        this.logger = logger;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        Thread t = new Thread(this::acceptLoop, "accept-loop");
        t.setDaemon(true);
        t.start();
    }

    private void acceptLoop() {
        try {
            while (running) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket);

                new Thread(handler, "client-" + socket.getPort()).start();
            }
        } catch (IOException e) {
            if (running) e.printStackTrace();
        }
    }

    public int getPort() {
        return serverSocket != null ? serverSocket.getLocalPort() : port;
    }

    public void stop() throws IOException {
        running = false;
        if (serverSocket != null) serverSocket.close();
        for (ClientHandler c : clients) c.close();
    }

    void broadcast(String message, ClientHandler sender) {
        for (ClientHandler c : clients) {
            if (c != sender) c.send(message);
        }
    }

    void removeClient(ClientHandler client) {
        if (clients.remove(client)) {
            broadcast(Protocol.serverMessage(client.getUsername() + " покинул чат"), client);
            logger.log("SERVER", client.getUsername() + " отключился");
        }
    }

    private class ClientHandler implements Runnable {
        private final Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private volatile String username;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        String getUsername() {
            return username;
        }

        void send(String message) {
            PrintWriter o = out;
            if (o != null) o.println(message);
        }

        void close() {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

                String joinLine = in.readLine();
                if (!Protocol.isJoin(joinLine)) {
                    close();
                    return;
                }
                username = Protocol.extractUsername(joinLine);
                if (username.isEmpty()) username = "Anonymous";


                clients.add(this);

                logger.log("SERVER", username + " подключился");
                broadcast(Protocol.serverMessage(username + " присоединился к чату"), this);

                String line;
                while ((line = in.readLine()) != null) {
                    if (Protocol.isExit(line)) break;
                    if (Protocol.isMessage(line)) {
                        String text = Protocol.extractMessage(line);
                        String full = username + ": " + text;
                        logger.log("SERVER", full);
                        broadcast(Protocol.chatMessage(full), this);
                    }
                }
            } catch (IOException ignored) {

            } finally {
                removeClient(this);
                close();
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Settings settings = new Settings(Paths.get("settings.txt"));
        ChatLogger logger = new ChatLogger(Paths.get("file.log"));
        ChatServer server = new ChatServer(settings.getPort(), logger);
        server.start();
        logger.log("SERVER", "Сервер запущен на порту " + server.getPort());
        System.out.println("Сервер запущен на порту " + server.getPort());

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                server.stop();
            } catch (IOException ignored) {
            }
        }));

        new CountDownLatch(1).await();
    }
}