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

class GameTeleportTest
{
    private Game game;
    private PrintStream originalOut;
    private boolean finished;

    @BeforeEach
    void setUp()
    {
        originalOut = System.out;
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
    void teleportRoomMovesPlayerToRandomDestination() throws Exception
    {
        Random random = new Random()
        {
            private int calls;

            @Override
            public int nextInt(int bound)
            {
                return calls++ == 0 ? 1 : 0;
            }
        };
        game = new Game(random);

        execute("go", "east");
        String output = execute("go", "north");

        assertFalse(finished);
        assertTrue(output.contains("You are teleported to another room."));
        assertTrue(output.contains("outside the main entrance of the university"));
        assertEquals("outside", game.getPlayer().getCurrentRoom().getName());

        output = execute("back", null);
        assertTrue(output.contains("in a lecture theater"));
    }
}
