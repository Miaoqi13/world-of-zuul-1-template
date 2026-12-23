package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandWordsTest
{
    private final CommandWords words = new CommandWords(Arrays.asList(
            "go", "quit", "help", "look", "take", "drop", "items", "eat", "back",
            "talk", "search", "map", "save", "load"));

    @Test
    void acceptsValidCommands()
    {
        for (String command : Arrays.asList("go", "quit", "help", "look", "take", "drop",
                "items", "eat", "back", "talk", "search", "map", "save", "load")) {
            assertTrue(words.isCommand(command));
        }
    }

    @Test
    void rejectsInvalidCommands()
    {
        assertFalse(words.isCommand("jump"));
        assertFalse(words.isCommand(null));
    }

    @Test
    void usesProvidedCommands()
    {
        CommandWords custom = new CommandWords(Arrays.asList("look"));

        assertTrue(custom.isCommand("look"));
        assertFalse(custom.isCommand("go"));
    }
}
