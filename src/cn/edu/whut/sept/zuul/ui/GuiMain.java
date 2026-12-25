package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.db.DatabaseManager;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * 图形界面入口类。
 */
public class GuiMain
{
    /**
     * 启动图形界面。
     * @param args 命令行参数
     */
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(new Runnable()
        {
            @Override
            public void run()
            {
                try {
                    DatabaseManager database = new DatabaseManager();
                    LoginFrame loginFrame = new LoginFrame(database);
                    loginFrame.setVisible(true);
                }
                catch (RuntimeException e) {
                    JOptionPane.showMessageDialog(null,
                            "数据库初始化失败：" + e.getMessage(),
                            "World of Zuul",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
