package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.Game;
import cn.edu.whut.sept.zuul.GameOutputCapture;
import cn.edu.whut.sept.zuul.Room;
import cn.edu.whut.sept.zuul.World;
import cn.edu.whut.sept.zuul.db.DatabaseManager;
import cn.edu.whut.sept.zuul.db.UserSettings;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 单机游戏主窗口。
 */
public class GameFrame extends JFrame
{
    private final DatabaseManager database;
    private final String username;
    private final JTextArea outputArea;
    private final JLabel statusLabel;
    private final JTextField commandField;
    private final Map<String, JButton> directionButtons;
    private Game game;
    private UserSettings settings;

    /**
     * 创建游戏主窗口。
     * @param database 数据库管理器
     * @param username 当前登录用户名
     */
    public GameFrame(DatabaseManager database, String username)
    {
        this.database = database;
        this.username = username;
        outputArea = new JTextArea();
        statusLabel = new JLabel(" ");
        commandField = new JTextField();
        directionButtons = new HashMap<>();
        settings = database.loadSettings(username);

        setTitle("World of Zuul - " + username);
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
        applySettings();
        startNewGame();
        setLocationRelativeTo(null);
    }

    /**
     * 构建窗口组件。
     */
    private void buildUi()
    {
        setLayout(new BorderLayout(8, 8));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));
        headerPanel.add(statusLabel, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setTabSize(4);
        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        add(scrollPane, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new GridLayout(0, 2, 6, 6));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        addDirectionButton(actionPanel, "north", "北 (N)");
        addDirectionButton(actionPanel, "south", "南 (S)");
        addDirectionButton(actionPanel, "east", "东 (E)");
        addDirectionButton(actionPanel, "west", "西 (W)");
        actionPanel.add(actionButton("查看 Look", new Runnable()
        {
            @Override
            public void run()
            {
                executeCommand("look");
            }
        }));
        actionPanel.add(actionButton("物品 Items", new Runnable()
        {
            @Override
            public void run()
            {
                executeCommand("items");
            }
        }));
        actionPanel.add(actionButton("地图 Map", new Runnable()
        {
            @Override
            public void run()
            {
                executeCommand("map");
            }
        }));
        actionPanel.add(actionButton("搜索 Search", new Runnable()
        {
            @Override
            public void run()
            {
                executeCommand("search");
            }
        }));
        actionPanel.add(actionButton("返回 Back", new Runnable()
        {
            @Override
            public void run()
            {
                executeCommand("back");
            }
        }));
        actionPanel.add(actionButton("帮助 Help", new Runnable()
        {
            @Override
            public void run()
            {
                executeCommand("help");
            }
        }));
        actionPanel.add(actionButton("拾取 Take", new Runnable()
        {
            @Override
            public void run()
            {
                promptCommand("take", "输入物品名称");
            }
        }));
        actionPanel.add(actionButton("丢弃 Drop", new Runnable()
        {
            @Override
            public void run()
            {
                promptCommand("drop", "输入物品名称");
            }
        }));
        actionPanel.add(actionButton("吃饼干 Eat", new Runnable()
        {
            @Override
            public void run()
            {
                promptCommand("eat", "输入物品名称（魔法饼干为 cookie）");
            }
        }));
        actionPanel.add(actionButton("对话 Talk", new Runnable()
        {
            @Override
            public void run()
            {
                promptCommand("talk", "输入 NPC 名称（例如 guide）");
            }
        }));
        actionPanel.add(actionButton("保存 Save", new Runnable()
        {
            @Override
            public void run()
            {
                saveToDatabase();
            }
        }));
        actionPanel.add(actionButton("读取 Load", new Runnable()
        {
            @Override
            public void run()
            {
                loadFromDatabase();
            }
        }));
        actionPanel.add(actionButton("设置 Settings", new Runnable()
        {
            @Override
            public void run()
            {
                openSettings();
            }
        }));
        actionPanel.add(actionButton("新游戏 New", new Runnable()
        {
            @Override
            public void run()
            {
                newGame();
            }
        }));
        actionPanel.add(actionButton("退出 Quit", new Runnable()
        {
            @Override
            public void run()
            {
                closeWindow();
            }
        }));
        actionPanel.add(new JLabel(""));
        add(actionPanel, BorderLayout.EAST);

        JPanel commandPanel = new JPanel(new BorderLayout(6, 6));
        commandPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        commandPanel.add(new JLabel("命令："), BorderLayout.WEST);
        commandPanel.add(commandField, BorderLayout.CENTER);
        JButton sendButton = new JButton("发送");
        sendButton.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                submitInputCommand();
            }
        });
        commandField.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                submitInputCommand();
            }
        });
        commandPanel.add(sendButton, BorderLayout.EAST);
        add(commandPanel, BorderLayout.SOUTH);
    }

    /**
     * 添加方向按钮。
     * @param panel 按钮面板
     * @param direction 方向
     * @param label 按钮文本
     */
    private void addDirectionButton(JPanel panel, final String direction, String label)
    {
        JButton button = actionButton(label, new Runnable()
        {
            @Override
            public void run()
            {
                executeCommand("go " + direction);
            }
        });
        directionButtons.put(direction, button);
        panel.add(button);
    }

    /**
     * 创建带有动作的按钮。
     * @param label 按钮文本
     * @param action 按钮动作
     * @return 按钮
     */
    private JButton actionButton(String label, final Runnable action)
    {
        JButton button = new JButton(label);
        button.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                action.run();
            }
        });
        return button;
    }

    /**
     * 开始新游戏。
     */
    private void startNewGame()
    {
        game = new Game(new World(new Random()), username);
        outputArea.setText("");
        append("Welcome to the World of Zuul!");
        append("当前用户：" + username);
        append("目标：找到钥匙，进入办公室，取得毕业证并返回起点。");
        executeCommand("look");
    }

    /**
     * 执行一条命令并显示输出。
     * @param command 命令文本
     */
    private void executeCommand(String command)
    {
        String normalized = command == null ? "" : command.trim();
        if (normalized.isEmpty()) {
            return;
        }
        if ("quit".equalsIgnoreCase(normalized) || "q".equalsIgnoreCase(normalized)) {
            closeWindow();
            return;
        }

        try {
            GameOutputCapture.Result result = GameOutputCapture.execute(game, normalized);
            append(result.getOutput());
            refreshStatus();
            if (result.isFinished()) {
                append("[游戏结束。可以点击“新游戏”重新开始。]");
            }
        }
        catch (RuntimeException e) {
            append("命令执行失败：" + e.getMessage());
        }
    }

    /**
     * 提交底部输入框中的命令。
     */
    private void submitInputCommand()
    {
        String command = commandField.getText();
        commandField.setText("");
        executeCommand(command);
    }

    /**
     * 在对话框中输入物品或 NPC 名称并执行命令。
     * @param commandWord 命令词
     * @param prompt 提示文本
     */
    private void promptCommand(String commandWord, String prompt)
    {
        String value = JOptionPane.showInputDialog(this, prompt, commandWord,
                JOptionPane.QUESTION_MESSAGE);
        if (value != null && !value.trim().isEmpty()) {
            executeCommand(commandWord + " " + value.trim());
        }
    }

    /**
     * 保存当前游戏到数据库。
     */
    private void saveToDatabase()
    {
        int slot = chooseSlot("保存游戏");
        if (slot < 0) {
            return;
        }
        byte[] state = game.saveState();
        if (state == null) {
            append("保存失败：无法序列化游戏状态。");
            return;
        }
        boolean saved = database.saveGame(username, slot, state);
        append(saved ? "已保存到数据库槽位 " + slot + "。" : "保存失败。");
    }

    /**
     * 从数据库读取游戏。
     */
    private void loadFromDatabase()
    {
        int slot = chooseSlot("读取游戏");
        if (slot < 0) {
            return;
        }
        byte[] state = database.loadGame(username, slot);
        if (state == null) {
            append("数据库中没有该槽位的存档。");
            return;
        }
        if (!game.loadState(state)) {
            append("存档损坏或不兼容。");
            return;
        }
        append("已从数据库槽位 " + slot + " 读取存档。");
        refreshStatus();
        executeCommand("look");
    }

    /**
     * 选择存档槽位。
     * @param title 对话框标题
     * @return 槽位编号，取消时返回 -1
     */
    private int chooseSlot(String title)
    {
        String[] slots = {"1", "2", "3"};
        Object choice = JOptionPane.showInputDialog(this, "请选择存档槽位", title,
                JOptionPane.QUESTION_MESSAGE, null, slots, slots[0]);
        if (choice == null) {
            return -1;
        }
        try {
            int slot = Integer.parseInt(choice.toString());
            return slot >= 1 && slot <= 3 ? slot : -1;
        }
        catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * 打开用户设置对话框。
     */
    private void openSettings()
    {
        JComboBox<String> themeBox = new JComboBox<>(new String[]{"light", "dark"});
        themeBox.setSelectedItem(settings.getTheme());
        JSpinner fontSizeSpinner = new JSpinner(
                new SpinnerNumberModel(settings.getFontSize(), 10, 30, 1));

        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
        panel.add(new JLabel("界面主题："));
        panel.add(themeBox);
        panel.add(new JLabel("字体大小："));
        panel.add(fontSizeSpinner);

        int result = JOptionPane.showConfirmDialog(this, panel, "用户设置",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        settings = new UserSettings((String) themeBox.getSelectedItem(),
                (Integer) fontSizeSpinner.getValue());
        if (!database.saveSettings(username, settings)) {
            append("设置保存失败。");
            return;
        }
        applySettings();
        append("设置已保存。");
    }

    /**
     * 应用当前主题和字体设置。
     */
    private void applySettings()
    {
        Font font = new Font("Monospaced", Font.PLAIN, settings.getFontSize());
        outputArea.setFont(font);
        commandField.setFont(font);

        boolean dark = "dark".equals(settings.getTheme());
        Color background = dark ? new Color(32, 34, 37) : Color.WHITE;
        Color foreground = dark ? new Color(230, 230, 230) : Color.BLACK;
        applyTheme(getContentPane(), background, foreground);
        outputArea.setBackground(background);
        outputArea.setForeground(foreground);
        commandField.setBackground(background);
        commandField.setForeground(foreground);
    }

    /**
     * 递归设置组件主题颜色。
     * @param component 组件
     * @param background 背景色
     * @param foreground 前景色
     */
    private void applyTheme(Component component, Color background, Color foreground)
    {
        if (component instanceof JPanel || component instanceof JScrollPane) {
            component.setBackground(background);
        }
        if (component instanceof JLabel) {
            component.setForeground(foreground);
        }
        if (component instanceof JButton) {
            component.setBackground(background);
            component.setForeground(foreground);
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                applyTheme(child, background, foreground);
            }
        }
    }

    /**
     * 刷新状态栏和方向按钮状态。
     */
    private void refreshStatus()
    {
        Room room = game.getPlayer().getCurrentRoom();
        statusLabel.setText("用户：" + username + "    房间：" + room.getShortDescription());
        setTitle("World of Zuul - " + username + " - " + room.getName());

        for (Map.Entry<String, JButton> entry : directionButtons.entrySet()) {
            entry.getValue().setEnabled(room.getExitDirections().contains(entry.getKey()));
        }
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
     * 确认并开始新游戏。
     */
    private void newGame()
    {
        int result = JOptionPane.showConfirmDialog(this,
                "确定开始新游戏吗？当前尚未保存的进度会丢失。",
                "新游戏",
                JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            startNewGame();
        }
    }

    /**
     * 关闭窗口并关闭数据库连接。
     */
    private void closeWindow()
    {
        database.close();
        dispose();
        System.exit(0);
    }
}
