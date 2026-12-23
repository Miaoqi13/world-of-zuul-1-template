package cn.edu.whut.sept.zuul;

/**
 * talk 命令的处理器。
 */
public class TalkHandler implements CommandHandler
{
    /**
     * 执行 talk 命令，与房间中的 NPC 对话。
     * @param game 游戏对象
     * @param command 待执行的命令
     * @return 总是返回 false
     */
    @Override
    public boolean execute(Game game, Command command)
    {
        game.talkTo(command);
        return false;
    }
}
