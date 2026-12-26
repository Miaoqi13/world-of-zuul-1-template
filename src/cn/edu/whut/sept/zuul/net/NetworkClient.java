package cn.edu.whut.sept.zuul.net;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

/**
 * 网络客户端连接类，封装服务器连接和命令收发。
 */
public class NetworkClient implements AutoCloseable
{
    private final Socket socket;
    private final DataInputStream input;
    private final DataOutputStream output;

    /**
     * 连接到指定服务器。
     * @param host 服务器主机
     * @param port 服务器端口
     * @throws IOException 连接失败时抛出
     */
    public NetworkClient(String host, int port) throws IOException
    {
        socket = new Socket(host, port);
        input = new DataInputStream(socket.getInputStream());
        output = new DataOutputStream(socket.getOutputStream());
    }

    /**
     * 发送一条命令并读取服务器响应。
     * @param command 命令文本
     * @return 服务器响应
     * @throws IOException 网络通信失败时抛出
     */
    public synchronized String send(String command) throws IOException
    {
        output.writeUTF(command);
        output.flush();
        return input.readUTF();
    }

    /**
     * 关闭网络连接。
     */
    @Override
    public synchronized void close()
    {
        try {
            socket.close();
        }
        catch (IOException ignored) {
            // 关闭失败不影响程序退出
        }
    }
}
