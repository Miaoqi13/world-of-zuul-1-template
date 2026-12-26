package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.net.NetworkClient;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 网络版游戏窗口。
 */
public class NetworkGameFrame extends JFrame
{
    private final JTextField hostField;
    private final JTextField portField;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JTextArea outputArea;
    private final JLabel statusLabel;
    private final JTextField commandField;
    private final JButton loginButton;
    private final JButton registerButton;
    private final JButton sendButton;
    private final Map<String, JButton> directionButtons;
    private final List<JButton> gameButtons;
    private NetworkClient client;
    private boolean loggedIn;
    private String currentUser;

    /**
     * 创建网络版游戏窗口。
     */
    public NetworkGameFrame()
    {
        hostField = new JTextField("localhost", 10);
        portField = new JTextField("5000", 5);
        usernameField = new JTextField(12);
        passwordField = new JPasswordField(12);
        outputArea = new JTextArea();
        statusLabel = new JLabel("未登录");
        commandField = new JTextField();
        loginButton = new JButton("登录");
        registerButton = new JButton("注册");
        sendButton = new JButton("发送");
        directionButtons = new HashMap<>();
        gameButtons = new ArrayList<>();

        setTitle("World of Zuul - 网络模式");
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosing(WindowEvent e)
            {
                closeWindow();
            }
        });
        setSize(1000, 720);
        setMinimumSize(new java.awt.Dimension(900, 620));
        buildUi();
        append("请填写服务器地址、用户名和密码，先注册再登录。");
        append("登录后可以使用右侧按钮、底部命令输入区或 who 查看在线玩家。");
        setLocationRelativeTo(null);
    }

    /**
     * 构建网络窗口组件。
     */
    private void buildUi()
    {
        setLayout(new BorderLayout(8, 8));

        JPanel connectionPanel = new JPanel(new BorderLayout(4, 4));
        connectionPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));
        JPanel fieldPanel = new JPanel(new GridLayout(2, 4, 6, 6));
        fieldPanel.add(new JLabel("服务器："));
        fieldPanel.add(hostField);
        fieldPanel.add(new JLabel("端口："));
        fieldPanel.add(portField);
        fieldPanel.add(new JLabel("用户名："));
        fieldPanel.add(usernameField);
        fieldPanel.add(new JLabel("密码："));
        fieldPanel.add(passwordField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttonPanel.add(registerButton);
        buttonPanel.add(loginButton);
        buttonPanel.add(statusLabel);
        connectionPanel.add(fieldPanel, BorderLayout.CENTER);
        connectionPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(connectionPanel, BorderLayout.NORTH);

        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        add(scrollPane, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new GridLayout(0, 2, 6, 6));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        addDirectionButton(actionPanel, "north", "北 (N)");
        addDirectionButton(actionPanel, "south", "南 (S)");
        addDirectionButton(actionPanel, "east", "东 (E)");
        addDirectionButton(actionPanel, "west", "西 (W)");
        addGameButton(actionPanel, "查看 Look", "look", null);
        addGameButton(actionPanel, "物品 Items", "items", null);
        addGameButton(actionPanel, "地图 Map", "map", null);
        addGameButton(actionPanel, "搜索 Search", "search", null);
        addGameButton(actionPanel, "返回 Back", "back", null);
        addGameButton(actionPanel, "帮助 Help", "help", null);
        addPromptButton(actionPanel, "拾取 Take", "take", "输入物品名称");
        addPromptButton(actionPanel, "丢弃 Drop", "drop", "输入物品名称");
        addPromptButton(actionPanel, "吃饼干 Eat", "eat", "输入物品名称（魔法饼干为 cookie）");
        addPromptButton(actionPanel, "对话 Talk", "talk", "输入 NPC 名称（例如 guide）");
        addGameButton(actionPanel, "在线 Who", "who", null);
        addGameButton(actionPanel, "退出 Quit", "quit", null);
        add(actionPanel, BorderLayout.EAST);

        JPanel commandPanel = new JPanel(new BorderLayout(6, 6));
        commandPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        commandPanel.add(new JLabel("命令："), BorderLayout.WEST);
        commandPanel.add(commandField, BorderLayout.CENTER);
        commandPanel.add(sendButton, BorderLayout.EAST);
        gameButtons.add(sendButton);
        add(commandPanel, BorderLayout.SOUTH);

        registerButton.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                register();
            }
        });
        loginButton.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                login();
            }
        });
        sendButton.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                submitCommand();
            }
        });
        commandField.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                submitCommand();
            }
        });

        setGameEnabled(false);
    }

    /**
     * 添加方向按钮。
     * @param panel 按钮面板
     * @param direction 方向
     * @param label 按钮文本
     */
    private void addDirectionButton(JPanel panel, final String direction, String label)
    {
        JButton button = new JButton(label);
        button.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                sendCommand("go " + direction);
            }
        });
        button.setEnabled(false);
        directionButtons.put(direction, button);
        gameButtons.add(button);
        panel.add(button);
    }

    /**
     * 添加直接发送固定命令的按钮。
     * @param panel 按钮面板
     * @param label 按钮文本
     * @param command 命令
     * @param prompt 提示文本，为 null 时不弹窗
     */
    private void addGameButton(JPanel panel, String label, final String command, final String prompt)
    {
        JButton button = new JButton(label);
        button.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                if (prompt == null) {
                    sendCommand(command);
                }
                else {
                    promptCommand(command, prompt);
                }
            }
        });
        button.setEnabled(false);
        gameButtons.add(button);
        panel.add(button);
    }

    /**
     * 添加需要输入参数的命令按钮。
     * @param panel 按钮面板
     * @param label 按钮文本
     * @param command 命令词
     * @param prompt 提示文本
     */
    private void addPromptButton(JPanel panel, String label, final String command, final String prompt)
    {
        addGameButton(panel, label, command, prompt);
    }

    /**
     * 注册账号。
     */
    private void register()
    {
        if (!ensureConnection()) {
            return;
        }
        if (!validateCredentials()) {
            return;
        }
        try {
            String response = client.send("register " + usernameField.getText().trim()
                    + " " + new String(passwordField.getPassword()));
            append(response);
        }
        catch (IOException e) {
            append("网络通信失败：" + e.getMessage());
        }
    }

    /**
     * 登录网络服务器。
     */
    private void login()
    {
        if (!ensureConnection()) {
            return;
        }
        if (!validateCredentials()) {
            return;
        }
        try {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String response = client.send("login " + username + " " + password);
            append(response);
            if (response.startsWith("OK")) {
                loggedIn = true;
                currentUser = username;
                statusLabel.setText("已登录：" + username);
                loginButton.setEnabled(false);
                registerButton.setEnabled(false);
                setGameEnabled(true);
            }
        }
        catch (IOException e) {
            append("网络通信失败：" + e.getMessage());
        }
    }

    /**
     * 确保已经连接服务器。
     * @return 已连接时返回 true
     */
    private boolean ensureConnection()
    {
        if (client != null) {
            return true;
        }
        try {
            int port = Integer.parseInt(portField.getText().trim());
            client = new NetworkClient(hostField.getText().trim(), port);
            append("已连接到 " + hostField.getText().trim() + ":" + port);
            return true;
        }
        catch (NumberFormatException e) {
            append("端口必须是数字。");
            return false;
        }
        catch (IOException e) {
            append("连接失败：" + e.getMessage());
            return false;
        }
    }

    /**
     * 校验连接和凭据输入。
     * @return 输入完整时返回 true
     */
    private boolean validateCredentials()
    {
        if (hostField.getText().trim().isEmpty() || portField.getText().trim().isEmpty()) {
            append("请输入服务器地址和端口。");
            return false;
        }
        if (usernameField.getText().trim().isEmpty()
                || passwordField.getPassword().length == 0) {
            append("请输入用户名和密码。");
            return false;
        }
        return true;
    }

    /**
     * 提交底部输入框中的命令。
     */
    private void submitCommand()
    {
        String command = commandField.getText();
        commandField.setText("");
        sendCommand(command);
    }

    /**
     * 发送命令并显示服务器响应。
     * @param command 命令文本
     */
    private void sendCommand(String command)
    {
        if (!loggedIn) {
            append("请先登录。");
            return;
        }
        String trimmed = command == null ? "" : command.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        try {
            String response = client.send(trimmed);
            append(response);
            if ("quit".equalsIgnoreCase(trimmed) || "q".equalsIgnoreCase(trimmed)) {
                closeWindow();
            }
        }
        catch (IOException e) {
            append("与服务器断开连接：" + e.getMessage());
            loggedIn = false;
            setGameEnabled(false);
            statusLabel.setText("连接已断开");
        }
    }

    /**
     * 提示输入物品或 NPC 名称并发送命令。
     * @param commandWord 命令词
     * @param prompt 提示文本
     */
    private void promptCommand(String commandWord, String prompt)
    {
        String value = JOptionPane.showInputDialog(this, prompt, commandWord,
                JOptionPane.QUESTION_MESSAGE);
        if (value != null && !value.trim().isEmpty()) {
            sendCommand(commandWord + " " + value.trim());
        }
    }

    /**
     * 设置游戏操作控件的可用状态。
     * @param enabled 是否启用
     */
    private void setGameEnabled(boolean enabled)
    {
        for (JButton button : gameButtons) {
            button.setEnabled(enabled);
        }
        commandField.setEnabled(enabled);
    }

    /**
     * 在输出区域追加文本。
     * @param text 文本
     */
    private void append(String text)
    {
        if (text == null || text.isEmpty()) {
            return;
        }
        outputArea.append(text);
        if (!text.endsWith("\n")) {
            outputArea.append("\n");
        }
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }

    /**
     * 断开连接并关闭窗口。
     */
    private void closeWindow()
    {
        if (client != null) {
            try {
                if (loggedIn) {
                    client.send("quit");
                }
            }
            catch (IOException ignored) {
                // 连接已经断开时直接关闭
            }
            client.close();
            client = null;
        }
        dispose();
        System.exit(0);
    }
}
