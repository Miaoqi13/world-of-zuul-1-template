package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSaveTest
{
    @TempDir
    Path tempDir;

    @Test
    void savesAndLoadsPlayerState()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "east"));
        game.takeItem(new Command("take", "chalk"));
        File saveFile = tempDir.resolve("save.dat").toFile();

        assertTrue(game.saveGame(saveFile));

        Game loaded = new Game();
        assertTrue(loaded.loadGame(saveFile));
        assertEquals("theater", loaded.getPlayer().getCurrentRoom().getName());
        assertTrue(loaded.getPlayer().hasItem("chalk"));
        assertFalse(loaded.getPlayer().getCurrentRoom().hasItem("chalk"));

        loaded.goBack();
        assertEquals("outside", loaded.getPlayer().getCurrentRoom().getName());
    }

    @Test
    void savesAndLoadsStateBytes()
    {
        Game game = new Game();
        game.goRoom(new Command("go", "east"));
        game.takeItem(new Command("take", "chalk"));

        byte[] state = game.saveState();

        Game loaded = new Game();
        assertTrue(loaded.loadState(state));
        assertEquals("theater", loaded.getPlayer().getCurrentRoom().getName());
        assertTrue(loaded.getPlayer().hasItem("chalk"));
    }

    @Test
    void loadMissingFileFails()
    {
        Game game = new Game();
        File missingFile = tempDir.resolve("missing.dat").toFile();

        assertFalse(game.loadGame(missingFile));
    }
}
