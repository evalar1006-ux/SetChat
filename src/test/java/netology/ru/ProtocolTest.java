package netology.ru;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProtocolTest {

    @Test
    void joinFormat() {
        assertEquals("JOIN:alice", Protocol.joinMessage("alice"));
        assertTrue(Protocol.isJoin("JOIN:alice"));
        assertFalse(Protocol.isJoin("MSG:hi"));
        assertEquals("alice", Protocol.extractUsername("JOIN:alice"));
    }

    @Test
    void messageFormat() {
        assertEquals("MSG:привет", Protocol.chatMessage("привет"));
        assertTrue(Protocol.isMessage("MSG:hello"));
        assertEquals("hello", Protocol.extractMessage("MSG:hello"));
    }

    @Test
    void serverFormat() {
        assertEquals("SERVER:bob joined", Protocol.serverMessage("bob joined"));
        assertTrue(Protocol.isServer("SERVER:bob joined"));
        assertEquals("bob joined", Protocol.extractServer("SERVER:bob joined"));
    }

    @Test
    void exitCommands() {
        assertTrue(Protocol.isExit("EXIT"));
        assertTrue(Protocol.isExit("/exit"));
        assertFalse(Protocol.isExit("exit please"));
        assertFalse(Protocol.isExit(null));
    }
}
