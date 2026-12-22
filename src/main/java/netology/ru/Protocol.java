package netology.ru;

public final class Protocol {
    public static final String JOIN_PREFIX = "JOIN:";
    public static final String MSG_PREFIX = "MSG:";
    public static final String SERVER_PREFIX = "SERVER:";
    public static final String EXIT_CMD = "EXIT";
    public static final String EXIT_ALIAS = "/exit";

    private Protocol() {
    }

    public static String joinMessage(String username) {
        return JOIN_PREFIX + username;
    }

    public static String chatMessage(String text) {
        return MSG_PREFIX + text;
    }

    public static String serverMessage(String text) {
        return SERVER_PREFIX + text;
    }

    public static boolean isJoin(String line) {
        return line != null && line.startsWith(JOIN_PREFIX);
    }

    public static boolean isMessage(String line) {
        return line != null && line.startsWith(MSG_PREFIX);
    }

    public static boolean isServer(String line) {
        return line != null && line.startsWith(SERVER_PREFIX);
    }

    public static boolean isExit(String line) {
        return EXIT_CMD.equals(line) || EXIT_ALIAS.equals(line);
    }

    public static String extractUsername(String joinLine) {
        return joinLine.substring(JOIN_PREFIX.length()).trim();
    }

    public static String extractMessage(String msgLine) {
        return msgLine.substring(MSG_PREFIX.length());
    }

    public static String extractServer(String srvLine) {
        return srvLine.substring(SERVER_PREFIX.length());
    }
}
