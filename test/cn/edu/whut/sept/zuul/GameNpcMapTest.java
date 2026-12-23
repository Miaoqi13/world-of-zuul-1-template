package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameNpcMapTest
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
    void talkToNpcAndUnknownNpc() throws Exception
    {
        execute("go", "west");

        String output = execute("talk", "guide");
        assertTrue(output.contains("The office door is locked."));

        output = execute("talk", "ghost");
        assertFalse(finished);
        assertTrue(output.contains("There is no ghost here."));
    }

    @Test
    void mapShowsVisitedRooms() throws Exception
    {
        String output = execute("map", null);
        assertTrue(output.contains("outside (current)"));

        execute("go", "east");
        output = execute("map", null);

        assertTrue(output.contains("outside"));
        assertTrue(output.contains("theater (current)"));
    }
}
