package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandWordsTest
{
    private final CommandWords words = new CommandWords(Arrays.asList(
            "go", "quit", "help", "look", "take", "drop", "items", "eat", "back"));

    @Test
    void acceptsValidCommands()
    {
        assertTrue(words.isCommand("go"));
        assertTrue(words.isCommand("help"));
        assertTrue(words.isCommand("quit"));
        assertTrue(words.isCommand("look"));
        assertTrue(words.isCommand("take"));
        assertTrue(words.isCommand("drop"));
        assertTrue(words.isCommand("items"));
        assertTrue(words.isCommand("eat"));
        assertTrue(words.isCommand("back"));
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
