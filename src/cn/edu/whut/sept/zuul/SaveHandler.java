package cn.edu.whut.sept.zuul;

/**
 * save 命令的处理器。
 */
public class SaveHandler implements CommandHandler
{
    /**
     * 执行 save 命令，保存当前游戏状态。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 总是返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.saveGame();
        return false;
    }
}
