package cn.edu.whut.sept.zuul;

/**
 * drop 命令的处理器。
 */
public class DropHandler implements CommandHandler
{
    /**
     * 执行 drop 命令，将物品放回当前房间。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 总是返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.dropItem(command);
        return false;
    }
}
