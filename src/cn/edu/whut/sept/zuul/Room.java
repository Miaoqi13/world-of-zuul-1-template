package cn.edu.whut.sept.zuul;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 该类表示游戏中的一个房间，保存房间描述、出口和物品。
 */
public class Room
{
    private String description;
    private HashMap<String, Room> exits;
    private Map<String, Item> items;

    /**
     * 创建一个没有出口和物品的房间。
     * @param description 房间描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new LinkedHashMap<>();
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
     * 获取包含出口和物品信息的房间描述。
     * @return 房间的完整描述
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString() + "\n" + getItemString();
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
     * 生成房间物品信息。
     * @return 包含物品列表和总重量的字符串
     */
    private String getItemString()
    {
        if (items.isEmpty()) {
            return "Items: none.";
        }

        String result = "Items:";
        for (Item item : items.values()) {
            result += "\n  " + item;
        }
        result += "\nTotal weight: " + getTotalWeight();
        return result;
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

    /**
     * 向房间中添加物品。
     * @param item 待添加的物品
     */
    public void addItem(Item item)
    {
        items.put(item.getName(), item);
    }

    /**
     * 根据名称获取房间中的物品。
     * @param itemName 物品名称
     * @return 物品，不存在时返回 null
     */
    public Item getItem(String itemName)
    {
        return items.get(itemName);
    }

    /**
     * 判断房间中是否有指定物品。
     * @param itemName 物品名称
     * @return 存在该物品时返回 true，否则返回 false
     */
    public boolean hasItem(String itemName)
    {
        return items.containsKey(itemName);
    }

    /**
     * 从房间中移除物品。
     * @param itemName 物品名称
     * @return 被移除的物品，不存在时返回 null
     */
    public Item removeItem(String itemName)
    {
        return items.remove(itemName);
    }

    /**
     * 获取房间中的所有物品。
     * @return 房间物品集合
     */
    public Collection<Item> getItems()
    {
        return Collections.unmodifiableCollection(items.values());
    }

    /**
     * 计算房间内物品的总重量。
     * @return 总重量
     */
    public int getTotalWeight()
    {
        int totalWeight = 0;
        for (Item item : items.values()) {
            totalWeight += item.getWeight();
        }
        return totalWeight;
    }
}
