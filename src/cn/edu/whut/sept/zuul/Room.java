package cn.edu.whut.sept.zuul;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 该类表示游戏中的一个房间，保存房间名称、描述、出口、物品和 NPC。
 */
public class Room implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String name;
    private String description;
    private HashMap<String, Room> exits;
    private Map<String, Item> items;
    private Map<String, String> lockedExits;
    private Map<String, Npc> npcs;

    /**
     * 创建一个房间，名称与描述相同。
     * @param description 房间描述
     */
    public Room(String description)
    {
        this(description, description);
    }

    /**
     * 创建一个具有名称和描述的房间。
     * @param name 房间名称
     * @param description 房间描述
     */
    public Room(String name, String description)
    {
        this.name = name;
        this.description = description;
        exits = new HashMap<>();
        items = new LinkedHashMap<>();
        lockedExits = new HashMap<>();
        npcs = new LinkedHashMap<>();
    }

    /**
     * 获取房间名称。
     * @return 房间名称
     */
    public String getName()
    {
        return name;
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
     * 获取房间所有出口方向。
     * @return 出口方向集合
     */
    public Collection<String> getExitDirections()
    {
        return Collections.unmodifiableSet(exits.keySet());
    }

    /**
     * 锁定指定方向的出口。
     * @param direction 方向
     * @param requiredItem 解锁所需物品名称
     */
    public void lockExit(String direction, String requiredItem)
    {
        lockedExits.put(direction, requiredItem);
    }

    /**
     * 判断指定方向的出口是否上锁。
     * @param direction 方向
     * @return 上锁时返回 true，否则返回 false
     */
    public boolean isLocked(String direction)
    {
        return lockedExits.containsKey(direction);
    }

    /**
     * 获取解锁指定方向所需的物品名称。
     * @param direction 方向
     * @return 所需物品名称，没有锁时返回 null
     */
    public String getRequiredItem(String direction)
    {
        return lockedExits.get(direction);
    }

    /**
     * 解除指定方向的锁定。
     * @param direction 方向
     */
    public void unlockExit(String direction)
    {
        lockedExits.remove(direction);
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
     * 获取包含出口、物品和 NPC 信息的房间描述。
     * @return 房间的完整描述
     */
    public String getLongDescription()
    {
        String result = "You are " + description + ".\n" + getExitString() + "\n" + getItemString();
        if (!npcs.isEmpty()) {
            result += "\n" + getNpcString();
        }
        return result;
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
     * 生成房间可见物品信息。
     * @return 包含可见物品列表和总重量的字符串
     */
    private String getItemString()
    {
        Collection<Item> visibleItems = getVisibleItems();
        if (visibleItems.isEmpty()) {
            return "Items: none.";
        }

        String result = "Items:";
        for (Item item : visibleItems) {
            result += "\n  " + item;
        }
        result += "\nTotal weight: " + getVisibleTotalWeight();
        return result;
    }

    /**
     * 生成房间 NPC 信息。
     * @return 包含所有 NPC 名称的字符串
     */
    private String getNpcString()
    {
        String result = "NPCs:";
        for (Npc npc : npcs.values()) {
            result += " " + npc.getName();
        }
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
     * 获取房间中的所有物品，包括隐藏物品。
     * @return 房间物品集合
     */
    public Collection<Item> getItems()
    {
        return Collections.unmodifiableCollection(items.values());
    }

    /**
     * 获取房间中的可见物品。
     * @return 可见物品集合
     */
    public Collection<Item> getVisibleItems()
    {
        List<Item> visibleItems = new ArrayList<>();
        for (Item item : items.values()) {
            if (!item.isHidden()) {
                visibleItems.add(item);
            }
        }
        return Collections.unmodifiableList(visibleItems);
    }

    /**
     * 计算房间内所有物品的总重量。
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

    /**
     * 计算房间内可见物品的总重量。
     * @return 可见物品总重量
     */
    public int getVisibleTotalWeight()
    {
        int totalWeight = 0;
        for (Item item : items.values()) {
            if (!item.isHidden()) {
                totalWeight += item.getWeight();
            }
        }
        return totalWeight;
    }

    /**
     * 向房间中添加 NPC。
     * @param npc NPC 对象
     */
    public void addNpc(Npc npc)
    {
        npcs.put(npc.getName(), npc);
    }

    /**
     * 根据名称获取房间中的 NPC。
     * @param npcName NPC 名称
     * @return NPC，不存在时返回 null
     */
    public Npc getNpc(String npcName)
    {
        return npcs.get(npcName);
    }
}
