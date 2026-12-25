package cn.edu.whut.sept.zuul.db;

import java.io.Serializable;

/**
 * 用户设置类，保存界面主题和字体大小。
 */
public class UserSettings implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String theme;
    private int fontSize;

    /**
     * 创建默认用户设置。
     */
    public UserSettings()
    {
        this("light", 14);
    }

    /**
     * 创建指定主题和字体大小的用户设置。
     * @param theme 界面主题
     * @param fontSize 字体大小
     */
    public UserSettings(String theme, int fontSize)
    {
        this.theme = theme;
        this.fontSize = fontSize;
    }

    /**
     * 获取界面主题。
     * @return 界面主题
     */
    public String getTheme()
    {
        return theme;
    }

    /**
     * 设置界面主题。
     * @param theme 界面主题
     */
    public void setTheme(String theme)
    {
        this.theme = theme;
    }

    /**
     * 获取字体大小。
     * @return 字体大小
     */
    public int getFontSize()
    {
        return fontSize;
    }

    /**
     * 设置字体大小。
     * @param fontSize 字体大小
     */
    public void setFontSize(int fontSize)
    {
        this.fontSize = fontSize;
    }
}
