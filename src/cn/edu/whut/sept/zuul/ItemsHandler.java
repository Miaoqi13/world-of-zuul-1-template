package cn.edu.whut.sept.zuul;

/**
 * items 命令的处理器。
 */
public class ItemsHandler implements CommandHandler
{
    /**
     * 执行 items 命令，显示房间和玩家背包中的物品。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 总是返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.showItems();
        return false;
    }
}
