package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameQuestTest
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
    void lockedDoorRequiresKey() throws Exception
    {
        execute("go", "south");

        String output = execute("go", "east");

        assertFalse(finished);
        assertTrue(output.contains("The door is locked."));
        assertEquals("lab", game.getPlayer().getCurrentRoom().getName());
    }

    @Test
    void questCanBeCompleted() throws Exception
    {
        execute("go", "west");
        assertTrue(execute("take", "key").contains("You take the key."));
        execute("go", "east");
        execute("go", "south");

        String output = execute("go", "east");
        assertTrue(output.contains("You unlock the door with the key."));
        assertTrue(output.contains("in the computing admin office"));

        execute("take", "diploma");
        assertFalse(finished);
        execute("go", "west");
        assertFalse(finished);

        output = execute("go", "north");

        assertTrue(finished);
        assertTrue(output.contains("You have completed your task. You win!"));
    }
}
