package cn.edu.whut.sept.zuul.db;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库管理类，负责用户账号、用户设置和游戏状态的持久化。
 */
public class DatabaseManager
{
    private static final String DEFAULT_URL = "jdbc:h2:./zuul-data;AUTO_SERVER=TRUE;FILE_LOCK=FILE";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";
    private static final int MIN_PASSWORD_LENGTH = 4;
    private static final int MAX_PASSWORD_LENGTH = 64;

    private Connection connection;
    private SecureRandom random;

    /**
     * 创建使用默认 H2 文件数据库的管理器。
     */
    public DatabaseManager()
    {
        this(DEFAULT_URL);
    }

    /**
     * 使用指定 JDBC 地址创建数据库管理器。
     * @param jdbcUrl H2 JDBC 地址
     */
    public DatabaseManager(String jdbcUrl)
    {
        try {
            connection = DriverManager.getConnection(jdbcUrl, DB_USER, DB_PASSWORD);
            random = new SecureRandom();
            createTables();
        }
        catch (SQLException e) {
            throw new IllegalStateException("无法连接数据库", e);
        }
    }

    /**
     * 创建数据库表。
     * @throws SQLException 执行建表语句失败时抛出
     */
    private void createTables() throws SQLException
    {
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS users ("
                    + "username VARCHAR(64) PRIMARY KEY, "
                    + "salt VARCHAR(64) NOT NULL, "
                    + "password_hash VARCHAR(128) NOT NULL)");
            statement.execute("CREATE TABLE IF NOT EXISTS user_settings ("
                    + "username VARCHAR(64) PRIMARY KEY, "
                    + "theme VARCHAR(20) NOT NULL, "
                    + "font_size INT NOT NULL)");
            statement.execute("CREATE TABLE IF NOT EXISTS game_saves ("
                    + "username VARCHAR(64) NOT NULL, "
                    + "slot INT NOT NULL, "
                    + "state BLOB NOT NULL, "
                    + "updated_at TIMESTAMP NOT NULL, "
                    + "PRIMARY KEY (username, slot))");
        }
    }

    /**
     * 注册用户并初始化默认设置。
     * @param username 用户名
     * @param password 密码
     * @return 注册成功时返回 true
     */
    public synchronized boolean register(String username, String password)
    {
        if (!isValidUsername(username) || !isValidPassword(password)) {
            return false;
        }

        String normalizedName = username.trim();
        String salt = generateSalt();
        String passwordHash = hashPassword(salt, password);
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement userStatement = connection.prepareStatement(
                    "INSERT INTO users (username, salt, password_hash) VALUES (?, ?, ?)");
                    PreparedStatement settingsStatement = connection.prepareStatement(
                            "INSERT INTO user_settings (username, theme, font_size) VALUES (?, ?, ?)")) {
                userStatement.setString(1, normalizedName);
                userStatement.setString(2, salt);
                userStatement.setString(3, passwordHash);
                userStatement.executeUpdate();

                settingsStatement.setString(1, normalizedName);
                settingsStatement.setString(2, new UserSettings().getTheme());
                settingsStatement.setInt(3, new UserSettings().getFontSize());
                settingsStatement.executeUpdate();
            }
            connection.commit();
            return true;
        }
        catch (SQLException e) {
            try {
                connection.rollback();
            }
            catch (SQLException ignored) {
                // 回滚失败时保留原始错误结果
            }
            return false;
        }
        finally {
            try {
                connection.setAutoCommit(true);
            }
            catch (SQLException ignored) {
                // 连接状态恢复失败时不影响注册结果
            }
        }
    }

    /**
     * 校验用户名和密码。
     * @param username 用户名
     * @param password 密码
     * @return 验证通过时返回 true
     */
    public synchronized boolean login(String username, String password)
    {
        if (username == null || password == null) {
            return false;
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT salt, password_hash FROM users WHERE username = ?")) {
            statement.setString(1, username.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return false;
                }
                String salt = resultSet.getString("salt");
                String expectedHash = resultSet.getString("password_hash");
                String actualHash = hashPassword(salt, password);
                return MessageDigest.isEqual(
                        expectedHash.getBytes(StandardCharsets.UTF_8),
                        actualHash.getBytes(StandardCharsets.UTF_8));
            }
        }
        catch (SQLException e) {
            return false;
        }
    }

    /**
     * 保存用户设置。
     * @param username 用户名
     * @param settings 用户设置
     * @return 保存成功时返回 true
     */
    public synchronized boolean saveSettings(String username, UserSettings settings)
    {
        if (username == null || settings == null) {
            return false;
        }

        String theme = "dark".equals(settings.getTheme()) ? "dark" : "light";
        int fontSize = Math.max(10, Math.min(30, settings.getFontSize()));
        try (PreparedStatement statement = connection.prepareStatement(
                "MERGE INTO user_settings (username, theme, font_size) KEY(username) VALUES (?, ?, ?)")) {
            statement.setString(1, username.trim());
            statement.setString(2, theme);
            statement.setInt(3, fontSize);
            statement.executeUpdate();
            return true;
        }
        catch (SQLException e) {
            return false;
        }
    }

    /**
     * 读取用户设置，不存在时返回默认设置。
     * @param username 用户名
     * @return 用户设置
     */
    public synchronized UserSettings loadSettings(String username)
    {
        if (username == null) {
            return new UserSettings();
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT theme, font_size FROM user_settings WHERE username = ?")) {
            statement.setString(1, username.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new UserSettings(resultSet.getString("theme"),
                            resultSet.getInt("font_size"));
                }
            }
        }
        catch (SQLException e) {
            return new UserSettings();
        }
        return new UserSettings();
    }

    /**
     * 保存用户的游戏状态。
     * @param username 用户名
     * @param slot 存档槽位
     * @param state 序列化后的游戏状态
     * @return 保存成功时返回 true
     */
    public synchronized boolean saveGame(String username, int slot, byte[] state)
    {
        if (username == null || state == null || slot < 1 || slot > 3) {
            return false;
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "MERGE INTO game_saves (username, slot, state, updated_at) KEY(username, slot) "
                        + "VALUES (?, ?, ?, CURRENT_TIMESTAMP)")) {
            statement.setString(1, username.trim());
            statement.setInt(2, slot);
            statement.setBytes(3, state);
            statement.executeUpdate();
            return true;
        }
        catch (SQLException e) {
            return false;
        }
    }

    /**
     * 读取用户的游戏状态。
     * @param username 用户名
     * @param slot 存档槽位
     * @return 序列化后的游戏状态，不存在时返回 null
     */
    public synchronized byte[] loadGame(String username, int slot)
    {
        if (username == null || slot < 1 || slot > 3) {
            return null;
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT state FROM game_saves WHERE username = ? AND slot = ?")) {
            statement.setString(1, username.trim());
            statement.setInt(2, slot);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBytes("state");
                }
            }
        }
        catch (SQLException e) {
            return null;
        }
        return null;
    }

    /**
     * 关闭数据库连接。
     */
    public synchronized void close()
    {
        try {
            if (connection != null) {
                connection.close();
            }
        }
        catch (SQLException ignored) {
            // 关闭失败不影响程序退出
        }
    }

    /**
     * 校验用户名格式。
     * @param username 用户名
     * @return 格式合法时返回 true
     */
    private boolean isValidUsername(String username)
    {
        if (username == null) {
            return false;
        }
        return username.trim().matches("[A-Za-z0-9_]{1,32}");
    }

    /**
     * 校验密码格式。
     * @param password 密码
     * @return 格式合法时返回 true
     */
    private boolean isValidPassword(String password)
    {
        return password != null && password.length() >= MIN_PASSWORD_LENGTH
                && password.length() <= MAX_PASSWORD_LENGTH;
    }

    /**
     * 生成随机盐值。
     * @return 十六进制盐值
     */
    private String generateSalt()
    {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return toHex(salt);
    }

    /**
     * 计算加盐后的密码哈希。
     * @param salt 盐值
     * @param password 密码
     * @return 十六进制哈希值
     */
    private String hashPassword(String salt, String password)
    {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String value = salt + ":" + password;
            return toHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        }
        catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前 JDK 不支持 SHA-256", e);
        }
    }

    /**
     * 将字节数组转换为十六进制字符串。
     * @param bytes 字节数组
     * @return 十六进制字符串
     */
    private String toHex(byte[] bytes)
    {
        StringBuilder result = new StringBuilder();
        for (byte value : bytes) {
            result.append(String.format("%02x", value));
        }
        return result.toString();
    }
}
