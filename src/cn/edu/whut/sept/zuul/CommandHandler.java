package cn.edu.whut.sept.zuul;

/**
 * 命令处理器接口，定义一条命令的执行方法。
 */
public interface CommandHandler
{
    /**
     * 执行一条命令。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 游戏需要结束时返回 true，否则返回 false
     */
    boolean execute(Game game, Command command);
}
