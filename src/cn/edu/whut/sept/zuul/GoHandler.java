package cn.edu.whut.sept.zuul;

/**
 * go 命令的处理器。
 */
public class GoHandler implements CommandHandler
{
    /**
     * 执行 go 命令，移动到指定方向的房间。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 总是返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.goRoom(command);
        return false;
    }
}
