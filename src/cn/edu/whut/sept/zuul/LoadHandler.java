package cn.edu.whut.sept.zuul;

/**
 * load 命令的处理器。
 */
public class LoadHandler implements CommandHandler
{
    /**
     * 执行 load 命令，读取已保存的游戏状态。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 总是返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.loadGame();
        return false;
    }
}
