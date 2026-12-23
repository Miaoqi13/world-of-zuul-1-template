package cn.edu.whut.sept.zuul;

/**
 * search 命令的处理器。
 */
public class SearchHandler implements CommandHandler
{
    /**
     * 执行 search 命令，查找当前房间中的隐藏物品。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 总是返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.searchRoom();
        return false;
    }
}
