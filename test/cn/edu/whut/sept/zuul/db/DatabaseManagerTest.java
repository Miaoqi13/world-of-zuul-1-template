package cn.edu.whut.sept.zuul.db;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseManagerTest
{
    private DatabaseManager database;

    @BeforeEach
    void setUp()
    {
        database = new DatabaseManager("jdbc:h2:mem:zuultest" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
    }

    @AfterEach
    void tearDown()
    {
        database.close();
    }

    @Test
    void registersAndLogsInUser()
    {
        assertTrue(database.register("alice", "secret"));
        assertTrue(database.login("alice", "secret"));
        assertFalse(database.login("alice", "wrong"));
        assertFalse(database.register("alice", "another"));
        assertFalse(database.register("bad name", "secret"));
        assertFalse(database.register("bob", "123"));
    }

    @Test
    void savesAndLoadsSettings()
    {
        assertTrue(database.register("alice", "secret"));

        assertTrue(database.saveSettings("alice", new UserSettings("dark", 20)));

        UserSettings settings = database.loadSettings("alice");
        assertEquals("dark", settings.getTheme());
        assertEquals(20, settings.getFontSize());
    }

    @Test
    void savesAndLoadsGameState()
    {
        assertTrue(database.register("alice", "secret"));
        byte[] state = {1, 2, 3, 4};

        assertTrue(database.saveGame("alice", 1, state));

        assertArrayEquals(state, database.loadGame("alice", 1));
        assertNull(database.loadGame("alice", 2));
        assertFalse(database.saveGame("alice", 4, state));
    }

    @Test
    void loadMissingSettingsReturnsDefaults()
    {
        UserSettings settings = database.loadSettings("nobody");

        assertEquals("light", settings.getTheme());
        assertEquals(14, settings.getFontSize());
    }
}
