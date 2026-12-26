package cn.edu.whut.sept.zuul;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

/**
 * 执行游戏命令并捕获其控制台输出，供图形界面和网络会话使用。
 */
public final class GameOutputCapture
{
    private static final Object LOCK = new Object();

    private GameOutputCapture()
    {
    }

    /**
     * 执行一条游戏命令并返回捕获到的输出。
     * @param game 游戏实例
     * @param command 用户输入的命令
     * @return 命令执行结果
     */
    public static Result execute(Game game, String command)
    {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream captured;
        try {
            captured = new PrintStream(buffer, true, "UTF-8");
        }
        catch (UnsupportedEncodingException e) {
            throw new IllegalStateException("当前环境不支持 UTF-8", e);
        }

        boolean finished;
        synchronized (LOCK) {
            PrintStream previous = game.getOutput();
            game.setOutput(captured);
            try {
                finished = game.processLine(command);
            }
            finally {
                captured.flush();
                game.setOutput(previous);
            }
        }

        String output = new String(buffer.toByteArray(), StandardCharsets.UTF_8);
        return new Result(output, finished);
    }

    /**
     * 命令执行结果。
     */
    public static final class Result
    {
        private final String output;
        private final boolean finished;

        /**
         * 创建命令执行结果。
         * @param output 命令输出
         * @param finished 游戏是否结束
         */
        private Result(String output, boolean finished)
        {
            this.output = output;
            this.finished = finished;
        }

        /**
         * 获取命令输出。
         * @return 命令输出
         */
        public String getOutput()
        {
            return output;
        }

        /**
         * 判断游戏是否结束。
         * @return 游戏结束时返回 true
         */
        public boolean isFinished()
        {
            return finished;
        }
    }
}
