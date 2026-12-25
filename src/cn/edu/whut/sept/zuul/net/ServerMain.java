package cn.edu.whut.sept.zuul.net;

import cn.edu.whut.sept.zuul.db.DatabaseManager;

import java.io.IOException;

/**
 * 网络服务器入口类。
 */
public class ServerMain
{
    /**
     * 启动网络游戏服务器。
     * @param args 第一个参数为可选端口，默认 5000
     */
    public static void main(String[] args)
    {
        int port = 5000;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            }
            catch (NumberFormatException e) {
                System.err.println("端口必须是数字。");
                return;
            }
        }

        DatabaseManager database = null;
        try {
            database = new DatabaseManager();
            final GameServer server = new GameServer(port, database);
            server.start();
            System.out.println("World of Zuul server listening on port " + server.getPort());
            final DatabaseManager finalDatabase = database;
            Runtime.getRuntime().addShutdownHook(new Thread(new Runnable()
            {
                @Override
                public void run()
                {
                    server.stop();
                    finalDatabase.close();
                }
            }));
        }
        catch (IOException e) {
            System.err.println("服务器启动失败：" + e.getMessage());
            if (database != null) {
                database.close();
            }
        }
    }
}
