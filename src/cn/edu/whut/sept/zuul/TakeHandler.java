package cn.edu.whut.sept.zuul;

/**
 * take 命令的处理器。
 */
public class TakeHandler implements CommandHandler
{
    /**
     * 执行 take 命令，拾取当前房间中的物品。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 总是返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.takeItem(command);
        return false;
    }
}
