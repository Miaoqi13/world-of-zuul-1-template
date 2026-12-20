package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandTest
{
    @Test
    void storesCommandAndSecondWord()
    {
        Command command = new Command("go", "east");

        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
        assertFalse(command.isUnknown());
        assertTrue(command.hasSecondWord());
    }

    @Test
    void commandWithoutSecondWord()
    {
        Command command = new Command("help", null);

        assertFalse(command.isUnknown());
        assertFalse(command.hasSecondWord());
        assertNull(command.getSecondWord());
    }

    @Test
    void unknownCommand()
    {
        Command command = new Command(null, null);

        assertTrue(command.isUnknown());
        assertNull(command.getCommandWord());
        assertFalse(command.hasSecondWord());
    }
}
