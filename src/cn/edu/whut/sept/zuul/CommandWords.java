package cn.edu.whut.sept.zuul;

/**
 * 该类保存游戏中所有合法命令词，并提供查询和显示方法。
 */
public class CommandWords
{
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 创建一个命令词集合。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断单词是否为合法命令。
     * @param aString 待检查的单词
     * @return 是合法命令时返回 true，否则返回 false
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 打印所有合法命令。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
