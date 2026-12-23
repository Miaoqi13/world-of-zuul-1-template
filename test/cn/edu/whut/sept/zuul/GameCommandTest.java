package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameCommandTest
{
    private Game game;
    private PrintStream originalOut;
    private boolean finished;

    @BeforeEach
    void setUp()
    {
        originalOut = System.out;
        game = new Game();
    }

    @AfterEach
    void restoreOut()
    {
        System.setOut(originalOut);
    }

    private String execute(Command command) throws Exception
    {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, "UTF-8"));
        try {
            finished = game.processCommand(command);
        }
        finally {
            System.setOut(originalOut);
        }
        return output.toString("UTF-8");
    }

    @Test
    void helpCommandPrintsCommands() throws Exception
    {
        String output = execute(new Command("help", null));

        assertFalse(finished);
        assertTrue(output.contains("Your command words are:"));
        assertTrue(output.contains("go"));
        assertTrue(output.contains("look"));
        assertTrue(output.contains("take"));
        assertTrue(output.contains("back"));
    }

    @Test
    void goCommandMovesToConnectedRoom() throws Exception
    {
        String output = execute(new Command("go", "east"));

        assertFalse(finished);
        assertTrue(output.contains("in a lecture theater"));
    }

    @Test
    void lookCommandShowsRoomItems() throws Exception
    {
        execute(new Command("go", "east"));
        String output = execute(new Command("look", null));

        assertFalse(finished);
        assertTrue(output.contains("in a lecture theater"));
        assertTrue(output.contains("chalk"));
    }

    @Test
    void goCommandAcceptsDirectionAlias() throws Exception
    {
        String output = execute(new Command("go", "e"));

        assertFalse(finished);
        assertTrue(output.contains("in a lecture theater"));
    }

    @Test
    void goCommandWithoutDirection() throws Exception
    {
        String output = execute(new Command("go", null));

        assertFalse(finished);
        assertTrue(output.contains("Go where?"));
    }

    @Test
    void goCommandToMissingExit() throws Exception
    {
        String output = execute(new Command("go", "north"));

        assertFalse(finished);
        assertTrue(output.contains("There is no door!"));
    }

    @Test
    void unknownCommand() throws Exception
    {
        String output = execute(new Command(null, null));

        assertFalse(finished);
        assertTrue(output.contains("I don't know what you mean..."));
    }

    @Test
    void quitCommandEndsGame() throws Exception
    {
        execute(new Command("quit", null));

        assertTrue(finished);
    }

    @Test
    void quitCommandWithExtraArgument() throws Exception
    {
        String output = execute(new Command("quit", "now"));

        assertFalse(finished);
        assertTrue(output.contains("Quit what?"));
    }
}
