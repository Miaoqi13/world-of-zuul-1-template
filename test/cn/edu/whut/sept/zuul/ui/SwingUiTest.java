package cn.edu.whut.sept.zuul.ui;

import cn.edu.whut.sept.zuul.db.DatabaseManager;
import cn.edu.whut.sept.zuul.net.GameServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Window;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SwingUiTest
{
    @AfterEach
    void disposeWindows() throws Exception
    {
        SwingUtilities.invokeAndWait(new Runnable()
        {
            @Override
            public void run()
            {
                for (Window window : Window.getWindows()) {
                    window.dispose();
                }
            }
        });
    }

    @Test
    void loginFrameRegistersAndOpensGameFrame() throws Exception
    {
        assumeDisplay();
        final DatabaseManager database = createDatabase();
        final String username = "gui" + System.nanoTime();
        final LoginFrame[] holder = new LoginFrame[1];
        try {
            SwingUtilities.invokeAndWait(new Runnable()
            {
                @Override
                public void run()
                {
                    LoginFrame frame = new LoginFrame(database);
                    frame.setVisible(true);
                    holder[0] = frame;
                }
            });

            final JTextField usernameField = findUsernameField(holder[0].getContentPane());
            final JPasswordField passwordField = findComponent(holder[0].getContentPane(),
                    JPasswordField.class);
            final JButton registerButton = findButton(holder[0].getContentPane(), "注册");
            final JButton loginButton = findButton(holder[0].getContentPane(), "登录");

            SwingUtilities.invokeAndWait(new Runnable()
            {
                @Override
                public void run()
                {
                    usernameField.setText(username);
                    passwordField.setText("secret");
                    registerButton.doClick();
                }
            });
            SwingUtilities.invokeAndWait(new Runnable()
            {
                @Override
                public void run()
                {
                    loginButton.doClick();
                }
            });

            GameFrame gameFrame = findWindow(GameFrame.class);
            assertNotNull(gameFrame);
            assertTrue(gameFrame.getTitle().contains(username));
        }
        finally {
            database.close();
        }
    }

    @Test
    void gameFrameExecutesCommandsFromButtons() throws Exception
    {
        assumeDisplay();
        final DatabaseManager database = createDatabase();
        final String username = "gui" + System.nanoTime();
        final GameFrame[] holder = new GameFrame[1];
        try {
            database.register(username, "secret");
            SwingUtilities.invokeAndWait(new Runnable()
            {
                @Override
                public void run()
                {
                    GameFrame frame = new GameFrame(database, username);
                    frame.setVisible(true);
                    holder[0] = frame;
                }
            });

            final JTextArea outputArea = findComponent(holder[0].getContentPane(),
                    JTextArea.class);
            final JButton eastButton = findButton(holder[0].getContentPane(), "东 (E)");
            final JButton northButton = findButton(holder[0].getContentPane(), "北 (N)");

            assertTrue(outputArea.getText().contains("outside the main entrance"));
            assertFalse(northButton.isEnabled());

            SwingUtilities.invokeAndWait(new Runnable()
            {
                @Override
                public void run()
                {
                    eastButton.doClick();
                }
            });

            assertTrue(outputArea.getText().contains("in a lecture theater"));
            assertTrue(northButton.isEnabled());
        }
        finally {
            database.close();
        }
    }

    @Test
    void networkFrameLogsInAndExecutesCommands() throws Exception
    {
        assumeDisplay();
        final DatabaseManager database = createDatabase();
        final GameServer server = new GameServer(0, database);
        server.start();
        final NetworkGameFrame[] holder = new NetworkGameFrame[1];
        final String username = "netgui" + System.nanoTime();
        try {
            SwingUtilities.invokeAndWait(new Runnable()
            {
                @Override
                public void run()
                {
                    NetworkGameFrame frame = new NetworkGameFrame();
                    frame.setVisible(true);
                    holder[0] = frame;
                }
            });

            final JTextField hostField = findTextFieldWithText(holder[0].getContentPane(),
                    "localhost");
            final JTextField portField = findTextFieldWithText(holder[0].getContentPane(),
                    "5000");
            final JTextField usernameField = findEmptyTextField(holder[0].getContentPane());
            final JPasswordField passwordField = findComponent(holder[0].getContentPane(),
                    JPasswordField.class);
            final JButton registerButton = findButton(holder[0].getContentPane(), "注册");
            final JButton loginButton = findButton(holder[0].getContentPane(), "登录");

            SwingUtilities.invokeAndWait(new Runnable()
            {
                @Override
                public void run()
                {
                    hostField.setText("localhost");
                    portField.setText(String.valueOf(server.getPort()));
                    usernameField.setText(username);
                    passwordField.setText("secret");
                    registerButton.doClick();
                }
            });
            SwingUtilities.invokeAndWait(new Runnable()
            {
                @Override
                public void run()
                {
                    loginButton.doClick();
                }
            });

            final JTextArea outputArea = findComponent(holder[0].getContentPane(),
                    JTextArea.class);
            final JButton eastButton = findButton(holder[0].getContentPane(), "东 (E)");
            assertTrue(outputArea.getText().contains("outside the main entrance"));

            SwingUtilities.invokeAndWait(new Runnable()
            {
                @Override
                public void run()
                {
                    eastButton.doClick();
                }
            });

            assertTrue(outputArea.getText().contains("in a lecture theater"));
        }
        finally {
            server.stop();
            database.close();
        }
    }

    private DatabaseManager createDatabase()
    {
        return new DatabaseManager("jdbc:h2:mem:uitest" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
    }

    private void assumeDisplay()
    {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(),
                "Swing tests require a graphical display");
    }

    private static GameFrame findWindow(Class<GameFrame> type)
    {
        for (Window window : Window.getWindows()) {
            if (type.isInstance(window) && window.isShowing()) {
                return type.cast(window);
            }
        }
        return null;
    }

    private static JTextField findUsernameField(Container root)
    {
        for (Component component : root.getComponents()) {
            if (component instanceof JPasswordField) {
                continue;
            }
            if (component instanceof JTextField) {
                return (JTextField) component;
            }
            if (component instanceof Container) {
                JTextField found = findUsernameField((Container) component);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static JTextField findEmptyTextField(Container root)
    {
        for (Component component : root.getComponents()) {
            if (component instanceof JPasswordField) {
                continue;
            }
            if (component instanceof JTextField
                    && ((JTextField) component).getText().isEmpty()) {
                return (JTextField) component;
            }
            if (component instanceof Container) {
                JTextField found = findEmptyTextField((Container) component);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static JTextField findTextFieldWithText(Container root, String text)
    {
        for (Component component : root.getComponents()) {
            if (component instanceof JTextField
                    && text.equals(((JTextField) component).getText())) {
                return (JTextField) component;
            }
            if (component instanceof Container) {
                JTextField found = findTextFieldWithText((Container) component, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static JButton findButton(Container root, String text)
    {
        for (Component component : root.getComponents()) {
            if (component instanceof JButton
                    && text.equals(((JButton) component).getText())) {
                return (JButton) component;
            }
            if (component instanceof Container) {
                JButton found = findButton((Container) component, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static <T extends Component> T findComponent(Container root, Class<T> type)
    {
        for (Component component : root.getComponents()) {
            if (type.isInstance(component)) {
                return type.cast(component);
            }
            if (component instanceof Container) {
                T found = findComponent((Container) component, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
