package cn.edu.whut.sept.zuul;

import java.io.Serializable;

/**
 * NPC 类，保存名称和对话内容。
 */
public class Npc implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String name;
    private String dialogue;

    /**
     * 创建一个 NPC。
     * @param name NPC 名称
     * @param dialogue 对话内容
     */
    public Npc(String name, String dialogue)
    {
        this.name = name;
        this.dialogue = dialogue;
    }

    /**
     * 获取 NPC 名称。
     * @return NPC 名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取 NPC 对话内容。
     * @return 对话内容
     */
    public String getDialogue()
    {
        return dialogue;
    }
}
