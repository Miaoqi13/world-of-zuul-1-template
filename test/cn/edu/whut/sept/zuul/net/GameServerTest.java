package cn.edu.whut.sept.zuul.net;

import cn.edu.whut.sept.zuul.db.DatabaseManager;
import org.junit.jupiter.api.Test;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameServerTest
{
    @Test
    void supportsTwoPlayersInSharedWorld() throws Exception
    {
        DatabaseManager database = new DatabaseManager(
                "jdbc:h2:mem:servertest" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
        GameServer server = new GameServer(0, database);
        server.start();
        try (TestClient alice = new TestClient(server.getPort());
                TestClient bob = new TestClient(server.getPort())) {
            assertTrue(alice.send("register alice secret").startsWith("OK"));
            assertTrue(alice.send("login alice secret").startsWith("OK"));
            assertTrue(bob.send("register bob secret").startsWith("OK"));
            assertTrue(bob.send("login bob secret").startsWith("OK"));

            String online = alice.send("who");
            assertTrue(online.contains("alice"));
            assertTrue(online.contains("bob"));

            assertTrue(alice.send("go east").contains("in a lecture theater"));
            assertTrue(alice.send("take chalk").contains("You take the chalk."));

            bob.send("go east");
            assertFalse(bob.send("look").contains("chalk"));
            assertTrue(bob.send("who").contains("theater"));
        }
        finally {
            server.stop();
            database.close();
        }
    }

    @Test
    void requiresLoginAndRejectsWrongPassword() throws Exception
    {
        DatabaseManager database = new DatabaseManager(
                "jdbc:h2:mem:servertest" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
        GameServer server = new GameServer(0, database);
        server.start();
        try (TestClient client = new TestClient(server.getPort())) {
            assertTrue(client.send("look").contains("请先登录"));
            assertTrue(client.send("register carol secret").startsWith("OK"));
            assertTrue(client.send("login carol wrong").startsWith("ERROR"));
            assertTrue(client.send("login carol secret").startsWith("OK"));
        }
        finally {
            server.stop();
            database.close();
        }
    }

    private static class TestClient implements AutoCloseable
    {
        private final Socket socket;
        private final DataInputStream input;
        private final DataOutputStream output;

        TestClient(int port) throws IOException
        {
            socket = new Socket("localhost", port);
            input = new DataInputStream(socket.getInputStream());
            output = new DataOutputStream(socket.getOutputStream());
        }

        String send(String command) throws IOException
        {
            output.writeUTF(command);
            output.flush();
            return input.readUTF();
        }

        @Override
        public void close() throws IOException
        {
            socket.close();
        }
    }
}
