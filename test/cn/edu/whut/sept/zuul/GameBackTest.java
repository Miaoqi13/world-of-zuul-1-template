package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameBackTest
{
    private Game game;
    private PrintStream originalOut;
    private boolean finished;

    @BeforeEach
    void setUp()
    {
        originalOut = System.out;
        game = new Game(new Random()
        {
            @Override
            public int nextInt(int bound)
            {
                return 1;
            }
        });
    }

    @AfterEach
    void restoreOut()
    {
        System.setOut(originalOut);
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
    void backReturnsThroughPreviousRooms() throws Exception
    {
        execute("go", "east");
        execute("go", "west");

        String output = execute("back", null);

        assertFalse(finished);
        assertTrue(output.contains("in a lecture theater"));

        output = execute("back", null);
        assertTrue(output.contains("outside the main entrance of the university"));

        output = execute("back", null);
        assertTrue(output.contains("You cannot go back."));
    }

    @Test
    void backAtStartShowsMessage() throws Exception
    {
        String output = execute("back", null);

        assertFalse(finished);
        assertTrue(output.contains("You cannot go back."));
    }
}
