package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 该类保存游戏中所有合法命令词，并提供查询和显示方法。
 */
public class CommandWords
{
    private final List<String> validCommands;

    /**
     * 根据传入的命令词创建命令词集合。
     * @param commands 合法命令词
     */
    public CommandWords(Collection<String> commands)
    {
        validCommands = new ArrayList<>(commands);
    }

    /**
     * 判断单词是否为合法命令。
     * @param aString 待检查的单词
     * @return 是合法命令时返回 true，否则返回 false
     */
    public boolean isCommand(String aString)
    {
        for(String command : validCommands) {
            if(command.equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 打印所有合法命令。
     */
    public void showAll()
    {
        for(String command : validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
