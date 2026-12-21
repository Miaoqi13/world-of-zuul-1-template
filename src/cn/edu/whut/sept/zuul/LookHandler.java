package cn.edu.whut.sept.zuul;

/**
 * look 命令的处理器。
 */
public class LookHandler implements CommandHandler
{
    /**
     * 执行 look 命令，显示当前房间信息。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 总是返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.look();
        return false;
    }
}
