package cn.edu.whut.sept.zuul;

import cn.edu.whut.sept.zuul.net.NetworkClientMain;
import cn.edu.whut.sept.zuul.net.ServerMain;
import cn.edu.whut.sept.zuul.ui.GuiMain;

import java.util.Arrays;

/**
 * 该类是程序的入口类。
 */
public class Main {

    /**
     * 创建游戏并开始运行。
     * @param args 命令行参数；--gui 启动图形界面，--server 启动服务器，--client 启动网络客户端
     */
    public static void main(String[] args) {
        if (args.length > 0) {
            if ("--gui".equals(args[0])) {
                GuiMain.main(new String[0]);
                return;
            }
            if ("--server".equals(args[0])) {
                ServerMain.main(Arrays.copyOfRange(args, 1, args.length));
                return;
            }
            if ("--client".equals(args[0])) {
                NetworkClientMain.main(Arrays.copyOfRange(args, 1, args.length));
                return;
            }
        }

        Game game = new Game();
        game.play();
    }
}
