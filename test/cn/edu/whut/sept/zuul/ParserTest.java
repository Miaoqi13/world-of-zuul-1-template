package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParserTest
{
    private InputStream originalIn;
    private PrintStream originalOut;

    @BeforeEach
    void saveStreams()
    {
        originalIn = System.in;
        originalOut = System.out;
    }

    @AfterEach
    void restoreStreams()
    {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private Command parse(String input)
    {
        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
        return new Parser(Arrays.asList("go", "quit", "help", "look", "take", "drop",
                "items", "eat", "back", "talk", "search", "map", "save", "load"))
                .getCommand();
    }

    @Test
    void parsesCommandWithSecondWord()
    {
        Command command = parse("go east");

        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
        assertFalse(command.isUnknown());
        assertTrue(command.hasSecondWord());
    }

    @Test
    void parsesCommandWithoutSecondWord()
    {
        Command command = parse("help");

        assertEquals("help", command.getCommandWord());
        assertNull(command.getSecondWord());
        assertFalse(command.hasSecondWord());
    }

    @Test
    void parsesLookCommand()
    {
        Command command = parse("look");

        assertEquals("look", command.getCommandWord());
        assertNull(command.getSecondWord());
        assertFalse(command.hasSecondWord());
    }

    @Test
    void parsesCommandsCaseInsensitively()
    {
        Command command = parse("GO EAST");

        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
    }

    @Test
    void usesInjectedInputAndOutputStreams() throws Exception
    {
        ByteArrayInputStream input = new ByteArrayInputStream(
                "look\n".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Parser parser = new Parser(Arrays.asList("look"), input,
                new PrintStream(output, true, "UTF-8"));

        Command command = parser.getCommand();

        assertEquals("look", command.getCommandWord());
        assertTrue(output.toString("UTF-8").contains("> "));
    }

    @Test
    void resolvesCommandAliases()
    {
        Command items = parse("INV");
        Command look = parse("l");

        assertEquals("items", items.getCommandWord());
        assertEquals("look", look.getCommandWord());
    }

    @Test
    void marksInvalidCommandAsUnknown()
    {
        Command command = parse("jump");

        assertTrue(command.isUnknown());
        assertNull(command.getCommandWord());
    }

    @Test
    void ignoresWordsAfterSecondWord()
    {
        Command command = parse("go east north");

        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
    }

    @Test
    void parsesEmptyLineAsUnknown()
    {
        Command command = parse("\n");

        assertTrue(command.isUnknown());
        assertNull(command.getSecondWord());
    }
}
