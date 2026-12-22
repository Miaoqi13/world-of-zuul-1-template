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

class GameItemCommandTest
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
    void takeCommandMovesItemToInventory() throws Exception
    {
        execute("go", "east");

        String output = execute("take", "chalk");

        assertFalse(finished);
        assertTrue(output.contains("You take the chalk."));
        assertTrue(game.getPlayer().hasItem("chalk"));
        assertFalse(game.getPlayer().getCurrentRoom().hasItem("chalk"));
    }

    @Test
    void takeCommandRejectsInvalidInput() throws Exception
    {
        execute("go", "east");

        assertTrue(execute("take", null).contains("Take what?"));
        assertTrue(execute("take", "nothing").contains("There is no nothing here."));
    }

    @Test
    void takeCommandRejectsOverweightItem() throws Exception
    {
        game.getPlayer().addItem(new Item("heavy", "a heavy item", 10));
        execute("go", "east");

        String output = execute("take", "chalk");

        assertTrue(output.contains("You cannot carry that much."));
        assertFalse(game.getPlayer().hasItem("chalk"));
        assertTrue(game.getPlayer().getCurrentRoom().hasItem("chalk"));
    }

    @Test
    void takeAllCommandTakesAvailableItems() throws Exception
    {
        execute("go", "east");

        String output = execute("take", "all");

        assertTrue(output.contains("You take the chalk."));
        assertTrue(game.getPlayer().hasItem("chalk"));
        assertFalse(game.getPlayer().getCurrentRoom().hasItem("chalk"));
    }

    @Test
    void dropCommandMovesItemBackToRoom() throws Exception
    {
        execute("go", "east");
        execute("take", "chalk");

        String output = execute("drop", "chalk");

        assertTrue(output.contains("You drop the chalk."));
        assertFalse(game.getPlayer().hasItem("chalk"));
        assertTrue(game.getPlayer().getCurrentRoom().hasItem("chalk"));
    }

    @Test
    void dropCommandRejectsInvalidInput() throws Exception
    {
        execute("go", "east");

        assertTrue(execute("drop", null).contains("Drop what?"));
        assertTrue(execute("drop", "book").contains("You don't have book."));
    }

    @Test
    void dropAllCommandDropsAllItems() throws Exception
    {
        execute("go", "east");
        execute("take", "chalk");

        String output = execute("drop", "all");

        assertTrue(output.contains("You drop all your items."));
        assertTrue(game.getPlayer().getItems().isEmpty());
        assertTrue(game.getPlayer().getCurrentRoom().hasItem("chalk"));
    }

    @Test
    void itemsCommandShowsRoomAndPlayerItems() throws Exception
    {
        execute("go", "east");
        execute("take", "chalk");

        String output = execute("items", null);

        assertTrue(output.contains("Room items:"));
        assertTrue(output.contains("Room total weight:"));
        assertTrue(output.contains("Your items:"));
        assertTrue(output.contains("Your total weight:"));
        assertTrue(output.contains("chalk"));
    }

    @Test
    void eatCookieIncreasesCapacity() throws Exception
    {
        game = new Game(randomForRoom(0));
        execute("go", "east");
        execute("take", "cookie");

        String output = execute("eat", "cookie");

        assertTrue(output.contains("You eat the magic cookie."));
        assertEquals(15, game.getPlayer().getCapacity());
        assertFalse(game.getPlayer().hasItem("cookie"));
    }

    @Test
    void eatCommandRejectsInvalidInput() throws Exception
    {
        execute("go", "east");

        assertTrue(execute("eat", null).contains("Eat what?"));
        assertTrue(execute("eat", "chalk").contains("You cannot eat that."));
        assertTrue(execute("eat", "cookie").contains("You don't have a cookie."));
    }
}
