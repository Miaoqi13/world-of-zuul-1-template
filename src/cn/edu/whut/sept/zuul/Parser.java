package cn.edu.whut.sept.zuul;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Collection;
import java.util.Locale;
import java.util.Scanner;

/**
 * 该类从终端读取用户输入，并将其解析为命令对象。命令词不区分大小写，并支持部分缩写。
 */
public class Parser
{
    private CommandWords commands;
    private Scanner reader;
    private PrintStream output;

    /**
     * 创建解析器，并初始化命令词集合和输入扫描器。
     * @param commands 合法命令词
     */
    public Parser(Collection<String> commands)
    {
        this(commands, System.in, null);
    }

    /**
     * 创建使用指定输入流和输出流的解析器。
     * @param commands 合法命令词
     * @param input 输入流
     * @param output 输出流，为 null 时使用 System.out
     */
    public Parser(Collection<String> commands, InputStream input, PrintStream output)
    {
        this.commands = new CommandWords(commands);
        reader = new Scanner(input == null ? System.in : input);
        this.output = output;
    }

    /**
     * 读取一行用户输入并解析为命令。
     * @return 解析得到的命令对象
     */
    public Command getCommand()
    {
        (output == null ? System.out : output).print("> ");
        return parse(reader.nextLine());
    }

    /**
     * 将一行文本解析为命令，不读取终端输入。
     * @param inputLine 用户输入的文本
     * @return 解析得到的命令对象
     */
    public Command parse(String inputLine)
    {
        String word1 = null;
        String word2 = null;

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if (word1 != null) {
            word1 = resolveAlias(word1.toLowerCase(Locale.ROOT));
        }
        if (word2 != null) {
            word2 = word2.toLowerCase(Locale.ROOT);
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 将常用命令缩写转换为完整命令词。
     * @param word 输入的命令词
     * @return 转换后的命令词
     */
    private String resolveAlias(String word)
    {
        if ("l".equals(word)) {
            return "look";
        }
        if ("i".equals(word) || "inv".equals(word)) {
            return "items";
        }
        if ("q".equals(word)) {
            return "quit";
        }
        if ("h".equals(word)) {
            return "help";
        }
        if ("b".equals(word)) {
            return "back";
        }
        if ("m".equals(word)) {
            return "map";
        }
        return word;
    }

    /**
     * 显示所有合法命令。
     */
    public void showCommands()
    {
        commands.showAll(output);
    }

    /**
     * 设置解析器使用的输出流。
     * @param output 输出流，为 null 时使用 System.out
     */
    public void setOutput(PrintStream output)
    {
        this.output = output;
    }
}
