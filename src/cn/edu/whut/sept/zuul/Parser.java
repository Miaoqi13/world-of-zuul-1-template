package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 该类从终端读取用户输入，并将其解析为命令对象。
 */
public class Parser
{
    private CommandWords commands;
    private Scanner reader;

    /**
     * 创建解析器，并初始化命令词集合和输入扫描器。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 读取一行用户输入并解析为命令。
     * @return 解析得到的命令对象
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 显示所有合法命令。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
