package cn.edu.whut.sept.zuul;

/**
 * quit 命令的处理器。
 */
public class QuitHandler implements CommandHandler
{
    /**
     * 执行 quit 命令，判断游戏是否结束。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 游戏需要结束时返回 true，否则返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        return game.quit(command);
    }
}
