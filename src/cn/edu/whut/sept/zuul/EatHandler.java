package cn.edu.whut.sept.zuul;

/**
 * eat 命令的处理器。
 */
public class EatHandler implements CommandHandler
{
    /**
     * 执行 eat 命令，吃下魔法饼干。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 总是返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.eatItem(command);
        return false;
    }
}
