package cn.edu.whut.sept.zuul;

/**
 * help 命令的处理器。
 */
public class HelpHandler implements CommandHandler
{
    /**
     * 执行 help 命令，显示帮助信息。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 总是返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.printHelp();
        return false;
    }
}
