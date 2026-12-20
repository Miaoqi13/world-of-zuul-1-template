package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandWordsTest
{
    private final CommandWords words = new CommandWords();

    @Test
    void acceptsValidCommands()
    {
        assertTrue(words.isCommand("go"));
        assertTrue(words.isCommand("help"));
        assertTrue(words.isCommand("quit"));
    }

    @Test
    void rejectsInvalidCommands()
    {
        assertFalse(words.isCommand("look"));
        assertFalse(words.isCommand(null));
    }
}
