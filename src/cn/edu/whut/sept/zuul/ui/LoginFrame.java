package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.db.DatabaseManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * 登录与注册窗口。
 */
public class LoginFrame extends JFrame
{
    private final DatabaseManager database;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JLabel messageLabel;

    /**
     * 创建登录窗口。
     * @param database 数据库管理器
     */
    public LoginFrame(DatabaseManager database)
    {
        this.database = database;
        setTitle("World of Zuul - 登录");
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosing(WindowEvent e)
            {
                LoginFrame.this.database.close();
                dispose();
                System.exit(0);
            }
        });

        usernameField = new JTextField(18);
        passwordField = new JPasswordField(18);
        messageLabel = new JLabel(" ", SwingConstants.CENTER);
        messageLabel.setForeground(Color.RED);

        JLabel titleLabel = new JLabel("World of Zuul", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 26));

        JPanel fieldsPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        fieldsPanel.add(new JLabel("用户名："));
        fieldsPanel.add(usernameField);
        fieldsPanel.add(new JLabel("密码："));
        fieldsPanel.add(passwordField);

        JLabel hintLabel = new JLabel("用户名限字母、数字、下划线，长度 1-32；密码长度 4-64。",
                SwingConstants.CENTER);
        hintLabel.setForeground(Color.DARK_GRAY);

        JPanel formPanel = new JPanel(new BorderLayout(8, 8));
        formPanel.setBorder(BorderFactory.createEmptyBorder(16, 24, 8, 24));
        formPanel.add(fieldsPanel, BorderLayout.CENTER);
        formPanel.add(hintLabel, BorderLayout.SOUTH);

        JButton loginButton = new JButton("登录");
        JButton registerButton = new JButton("注册");
        JButton networkButton = new JButton("网络模式");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(networkButton);

        JPanel southPanel = new JPanel(new BorderLayout(4, 4));
        southPanel.add(buttonPanel, BorderLayout.CENTER);
        southPanel.add(messageLabel, BorderLayout.SOUTH);

        JPanel contentPanel = new JPanel(new BorderLayout(8, 8));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        contentPanel.add(titleLabel, BorderLayout.NORTH);
        contentPanel.add(formPanel, BorderLayout.CENTER);
        contentPanel.add(southPanel, BorderLayout.SOUTH);
        setContentPane(contentPanel);

        loginButton.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                attemptLogin();
            }
        });
        registerButton.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                attemptRegister();
            }
        });
        networkButton.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                database.close();
                dispose();
                NetworkGameFrame frame = new NetworkGameFrame();
                frame.setVisible(true);
            }
        });

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    /**
     * 校验数据库中的用户账号并进入游戏。
     */
    private void attemptLogin()
    {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            showMessage("请输入用户名和密码。", true);
            return;
        }
        if (!database.login(username, password)) {
            showMessage("用户名或密码错误。", true);
            return;
        }

        GameFrame gameFrame = new GameFrame(database, username);
        gameFrame.setVisible(true);
        dispose();
    }

    /**
     * 注册新用户。
     */
    private void attemptRegister()
    {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (database.register(username, password)) {
            showMessage("注册成功，请登录。", false);
        }
        else {
            showMessage("注册失败：用户名已存在或格式不正确。", true);
        }
    }

    /**
     * 显示提示信息。
     * @param message 提示文本
     * @param error 是否为错误提示
     */
    private void showMessage(String message, boolean error)
    {
        messageLabel.setForeground(error ? Color.RED : new Color(0, 128, 0));
        messageLabel.setText(message);
    }
}
