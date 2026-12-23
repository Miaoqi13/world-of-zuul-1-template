package cn.edu.whut.sept.zuul;

/**
 * map 命令的处理器。
 */
public class MapHandler implements CommandHandler
{
    /**
     * 执行 map 命令，显示已经访问过的房间。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 总是返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.showMap();
        return false;
    }
}
