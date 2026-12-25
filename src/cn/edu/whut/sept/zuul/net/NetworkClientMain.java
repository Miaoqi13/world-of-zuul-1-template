package cn.edu.whut.sept.zuul.net;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.Locale;

/**
 * 网络客户端入口类。
 */
public class NetworkClientMain
{
    /**
     * 启动网络客户端。
     * @param args 第一个参数为主机名，第二个参数为端口，默认 localhost:5000
     */
    public static void main(String[] args)
    {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = 5000;
        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1]);
            }
            catch (NumberFormatException e) {
                System.err.println("端口必须是数字。");
                return;
            }
        }

        try (Socket socket = new Socket(host, port);
                DataInputStream input = new DataInputStream(socket.getInputStream());
                DataOutputStream output = new DataOutputStream(socket.getOutputStream());
                BufferedReader console = new BufferedReader(new InputStreamReader(System.in))) {
            System.out.println("已连接到 " + host + ":" + port);
            System.out.println("请先注册或登录：");
            System.out.println("  register <用户名> <密码>");
            System.out.println("  login <用户名> <密码>");
            System.out.println("登录后可以执行游戏命令，who 查看在线玩家，quit 退出。");

            boolean loggedIn = false;
            while (true) {
                System.out.print(loggedIn ? "> " : "登录> ");
                String line = console.readLine();
                if (line == null) {
                    break;
                }
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                output.writeUTF(line);
                output.flush();

                String response;
                try {
                    response = input.readUTF();
                }
                catch (EOFException e) {
                    System.out.println("服务器已断开连接。");
                    break;
                }
                System.out.println(response);

                if (!loggedIn && line.toLowerCase(Locale.ROOT).startsWith("login ")
                        && response.startsWith("OK")) {
                    loggedIn = true;
                }
                if ("quit".equalsIgnoreCase(line) || "q".equalsIgnoreCase(line)) {
                    break;
                }
            }
        }
        catch (IOException e) {
            System.err.println("连接失败：" + e.getMessage());
        }
    }
}
