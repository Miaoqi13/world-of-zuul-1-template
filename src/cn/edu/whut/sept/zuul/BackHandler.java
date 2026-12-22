package cn.edu.whut.sept.zuul;

/**
 * back 命令的处理器。
 */
public class BackHandler implements CommandHandler
{
    /**
     * 执行 back 命令，返回上一个房间。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 总是返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.goBack();
        return false;
    }
}
