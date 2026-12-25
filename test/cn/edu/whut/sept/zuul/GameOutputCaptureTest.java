package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameOutputCaptureTest
{
    @Test
    void executesCommandAndRestoresOutput()
    {
        Game game = new Game();
        PrintStream original = System.out;

        GameOutputCapture.Result result = GameOutputCapture.execute(game, "go east");

        assertSame(original, System.out);
        assertTrue(result.getOutput().contains("in a lecture theater"));
        assertFalse(result.isFinished());
    }

    @Test
    void reportsFinishedGame()
    {
        Game game = new Game();

        GameOutputCapture.Result result = GameOutputCapture.execute(game, "quit");

        assertTrue(result.isFinished());
    }
}
