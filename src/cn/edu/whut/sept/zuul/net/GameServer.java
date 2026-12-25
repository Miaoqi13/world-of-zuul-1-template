package cn.edu.whut.sept.zuul.net;

import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.GameOutputCapture;
import cn.edu.whut.sept.zuul.World;
import cn.edu.whut.sept.zuul.db.DatabaseManager;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 网络游戏服务器，支持多个客户端登录并共享同一个游戏世界。
 */
public class GameServer
{
    private final int port;
    private final DatabaseManager database;
    private final World world;
    private final Set<ClientSession> sessions;
    private ServerSocket serverSocket;
    private ExecutorService executor;
    private Thread acceptThread;
    private volatile boolean running;

    /**
     * 创建游戏服务器。
     * @param port 监听端口，0 表示由系统选择空闲端口
     * @param database 数据库管理器
     */
    public GameServer(int port, DatabaseManager database)
    {
        this.port = port;
        this.database = database;
        this.world = new World(new Random());
        this.sessions = Collections.synchronizedSet(new HashSet<ClientSession>());
    }

    /**
     * 启动服务器并在后台接收客户端连接。
     * @throws IOException 无法绑定端口时抛出
     */
    public void start() throws IOException
    {
        serverSocket = new ServerSocket(port);
        executor = Executors.newCachedThreadPool();
        running = true;
        acceptThread = new Thread(new Runnable()
        {
            @Override
            public void run()
            {
                acceptLoop();
            }
        }, "zuul-accept");
        acceptThread.setDaemon(false);
        acceptThread.start();
    }

    /**
     * 接收客户端连接。
     */
    private void acceptLoop()
    {
        while (running) {
            try {
                Socket socket = serverSocket.accept();
                ClientSession session = new ClientSession(socket);
                executor.submit(session);
            }
            catch (IOException e) {
                if (running) {
                    System.err.println("接受客户端连接失败：" + e.getMessage());
                }
            }
        }
    }

    /**
     * 获取实际监听端口。
     * @return 监听端口
     */
    public int getPort()
    {
        return serverSocket == null ? port : serverSocket.getLocalPort();
    }

    /**
     * 停止服务器并关闭所有客户端连接。
     */
    public void stop()
    {
        running = false;
        if (serverSocket != null) {
            try {
                serverSocket.close();
            }
            catch (IOException ignored) {
                // 关闭服务器套接字失败时继续关闭客户端
            }
        }
        synchronized (sessions) {
            for (ClientSession session : new HashSet<>(sessions)) {
                session.close();
            }
            sessions.clear();
        }
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    /**
     * 添加在线会话。
     * @param session 客户端会话
     */
    private void addSession(ClientSession session)
    {
        sessions.add(session);
    }

    /**
     * 移除在线会话。
     * @param session 客户端会话
     */
    private void removeSession(ClientSession session)
    {
        sessions.remove(session);
    }

    /**
     * 判断用户是否已经在线。
     * @param username 用户名
     * @return 在线时返回 true
     */
    private boolean isOnline(String username)
    {
        synchronized (sessions) {
            for (ClientSession session : sessions) {
                if (session.isLoggedIn() && username.equalsIgnoreCase(session.getUsername())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 生成在线玩家列表。
     * @return 在线玩家信息
     */
    private String listOnlinePlayers()
    {
        StringBuilder result = new StringBuilder("在线玩家：");
        synchronized (sessions) {
            for (ClientSession session : sessions) {
                if (session.isLoggedIn()) {
                    result.append("\n  ").append(session.getUsername())
                            .append(" - ").append(session.getCurrentRoomName());
                }
            }
        }
        return result.toString();
    }

    /**
     * 单个客户端会话。
     */
    private class ClientSession implements Runnable
    {
        private final Socket socket;
        private final DataInputStream input;
        private final DataOutputStream output;
        private Game game;
        private String username;
        private volatile boolean closed;

        ClientSession(Socket socket) throws IOException
        {
            this.socket = socket;
            this.input = new DataInputStream(socket.getInputStream());
            this.output = new DataOutputStream(socket.getOutputStream());
        }

        @Override
        public void run()
        {
            try {
                while (!closed) {
                    String line;
                    try {
                        line = input.readUTF();
                    }
                    catch (EOFException e) {
                        break;
                    }
                    String response = handleCommand(line);
                    output.writeUTF(response == null ? "" : response);
                    output.flush();
                }
            }
            catch (IOException e) {
                // 客户端断开连接
            }
            finally {
                close();
            }
        }

        /**
         * 处理一条客户端命令并生成响应。
         * @param line 客户端命令
         * @return 响应文本
         */
        private String handleCommand(String line)
        {
            String trimmed = line == null ? "" : line.trim();
            if (trimmed.isEmpty()) {
                return "请输入命令。";
            }

            String[] parts = trimmed.split("\\s+", 3);
            String command = parts[0].toLowerCase(Locale.ROOT);
            if (username == null) {
                if ("login".equals(command)) {
                    return handleLogin(parts);
                }
                if ("register".equals(command)) {
                    return handleRegister(parts);
                }
                if ("help".equals(command)) {
                    return preLoginHelp();
                }
                if ("quit".equals(command) || "q".equals(command)) {
                    closed = true;
                    return "Good bye.";
                }
                return "请先登录。可用命令：login <用户名> <密码>、register <用户名> <密码>、help、quit。";
            }

            if ("quit".equals(command) || "q".equals(command)) {
                closed = true;
                return "Good bye.";
            }
            if ("who".equals(command)) {
                return listOnlinePlayers();
            }
            if ("login".equals(command) || "register".equals(command)) {
                return "已经登录。";
            }
            if ("save".equals(command) || "load".equals(command)) {
                return "网络模式请使用服务器数据库保存功能，不能使用本地 save/load 命令。";
            }

            GameOutputCapture.Result result = GameOutputCapture.execute(game, trimmed);
            return result.getOutput();
        }

        /**
         * 处理登录命令。
         * @param parts 命令分段
         * @return 响应文本
         */
        private String handleLogin(String[] parts)
        {
            if (parts.length < 3) {
                return "ERROR 用法：login <用户名> <密码>";
            }
            String name = parts[1];
            String password = parts[2];
            if (!database.login(name, password)) {
                return "ERROR 登录失败：用户名或密码错误。";
            }
            if (isOnline(name)) {
                return "ERROR 登录失败：该用户已经在线。";
            }

            game = new Game(world, name);
            username = name;
            addSession(this);
            String lookOutput = GameOutputCapture.execute(game, "look").getOutput();
            return "OK 登录成功。\n" + lookOutput;
        }

        /**
         * 处理注册命令。
         * @param parts 命令分段
         * @return 响应文本
         */
        private String handleRegister(String[] parts)
        {
            if (parts.length < 3) {
                return "ERROR 用法：register <用户名> <密码>";
            }
            if (database.register(parts[1], parts[2])) {
                return "OK 注册成功，请使用 login 登录。";
            }
            return "ERROR 注册失败：用户名已存在或格式不正确。";
        }

        /**
         * 登录前的帮助文本。
         * @return 帮助文本
         */
        private String preLoginHelp()
        {
            return "World of Zuul 网络模式\n"
                    + "register <用户名> <密码>  注册账号\n"
                    + "login <用户名> <密码>     登录并开始游戏\n"
                    + "who                      登录后查看在线玩家\n"
                    + "quit                     退出";
        }

        boolean isLoggedIn()
        {
            return username != null;
        }

        String getUsername()
        {
            return username;
        }

        String getCurrentRoomName()
        {
            if (game == null) {
                return "";
            }
            return game.getPlayer().getCurrentRoom().getName();
        }

        void close()
        {
            closed = true;
            try {
                socket.close();
            }
            catch (IOException ignored) {
                // 关闭连接失败时忽略
            }
            removeSession(this);
        }
    }
}
