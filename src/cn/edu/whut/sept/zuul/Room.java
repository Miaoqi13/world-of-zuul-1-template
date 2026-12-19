package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 该类表示游戏中的一个房间，保存房间描述和出口信息。
 */
public class Room
{
    private String description;
    private HashMap<String, Room> exits;

    /**
     * 创建一个没有出口的房间。
     * @param description 房间描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 设置指定方向的出口。
     * @param direction 方向
     * @param neighbor 相邻房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述。
     * @return 房间描述
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取包含出口信息的房间描述。
     * @return 房间的完整描述
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 生成出口信息。
     * @return 以 "Exits:" 开头、包含所有出口方向的字符串
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 获取指定方向的相邻房间。
     * @param direction 方向
     * @return 相邻房间，没有出口时返回 null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}
