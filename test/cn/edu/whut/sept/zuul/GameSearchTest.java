package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSearchTest
{
    private Game game;
    private PrintStream originalOut;
    private boolean finished;

    @BeforeEach
    void setUp()
    {
        originalOut = System.out;
        game = new Game(randomForRoom(1));
    }

    @AfterEach
    void restoreOut()
    {
        System.setOut(originalOut);
    }

    private static Random randomForRoom(final int roomIndex)
    {
        return new Random()
        {
            @Override
            public int nextInt(int bound)
            {
                return roomIndex;
            }
        };
    }

    private String execute(String commandWord, String secondWord) throws Exception
    {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, "UTF-8"));
        try {
            finished = game.processCommand(new Command(commandWord, secondWord));
        }
        finally {
            System.setOut(originalOut);
        }
        return output.toString("UTF-8");
    }

    @Test
    void searchRevealsHiddenItem() throws Exception
    {
        execute("go", "east");

        String output = execute("look", null);
        assertFalse(output.contains("coin"));

        output = execute("take", "coin");
        assertTrue(output.contains("There is no coin here."));

        output = execute("search", null);
        assertTrue(output.contains("You find:"));
        assertTrue(output.contains("coin"));

        assertTrue(execute("look", null).contains("coin"));
        output = execute("take", "coin");
        assertTrue(output.contains("You take the coin."));
        assertTrue(game.getPlayer().hasItem("coin"));
    }
}
