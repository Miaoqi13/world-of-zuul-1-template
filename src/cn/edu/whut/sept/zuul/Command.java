package cn.edu.whut.sept.zuul;

/**
 * 该类的对象表示用户输入的一条命令，保存命令词和第二个单词。
 */
public class Command
{
    private String commandWord;
    private String secondWord;

    /**
     * 创建一个命令对象。
     * @param firstWord 命令词，无法识别时为 null
     * @param secondWord 第二个单词，没有时为 null
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取命令词。
     * @return 命令词
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取第二个单词。
     * @return 第二个单词
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断命令是否无法识别。
     * @return 命令词为 null 时返回 true，否则返回 false
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断命令是否带有第二个单词。
     * @return 第二个单词不为 null 时返回 true，否则返回 false
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
