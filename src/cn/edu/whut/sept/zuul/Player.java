package cn.edu.whut.sept.zuul;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 玩家类，保存玩家的姓名、当前位置、随身物品、负重上限、移动历史和访问过的房间。
 */
public class Player implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String name;
    private Room currentRoom;
    private Map<String, Item> inventory;
    private int capacity;
    private Deque<Room> roomHistory;
    private Set<Room> visitedRooms;

    /**
     * 创建一个玩家。
     * @param name 玩家姓名
     * @param currentRoom 玩家初始房间
     * @param capacity 负重上限
     */
    public Player(String name, Room currentRoom, int capacity)
    {
        this.name = name;
        this.currentRoom = currentRoom;
        this.capacity = capacity;
        inventory = new LinkedHashMap<>();
        roomHistory = new ArrayDeque<>();
        visitedRooms = new LinkedHashSet<>();
        visitedRooms.add(currentRoom);
    }

    /**
     * 获取玩家姓名。
     * @return 玩家姓名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取玩家当前所在房间。
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 移动到新的房间，并记录原来的房间。
     * @param newRoom 新的房间
     */
    public void moveTo(Room newRoom)
    {
        roomHistory.addLast(currentRoom);
        currentRoom = newRoom;
        visitedRooms.add(newRoom);
    }

    /**
     * 返回上一个房间。
     * @return 存在上一个房间时返回 true，否则返回 false
     */
    public boolean goBack()
    {
        if (roomHistory.isEmpty()) {
            return false;
        }
        currentRoom = roomHistory.removeLast();
        visitedRooms.add(currentRoom);
        return true;
    }

    /**
     * 获取玩家访问过的房间。
     * @return 访问过的房间集合
     */
    public Collection<Room> getVisitedRooms()
    {
        return Collections.unmodifiableCollection(visitedRooms);
    }

    /**
     * 获取玩家负重上限。
     * @return 负重上限
     */
    public int getCapacity()
    {
        return capacity;
    }

    /**
     * 获取玩家随身物品。
     * @return 随身物品集合
     */
    public Collection<Item> getItems()
    {
        return Collections.unmodifiableCollection(inventory.values());
    }

    /**
     * 根据名称获取玩家随身物品。
     * @param itemName 物品名称
     * @return 物品，不存在时返回 null
     */
    public Item getItem(String itemName)
    {
        return inventory.get(itemName);
    }

    /**
     * 判断玩家是否携带指定物品。
     * @param itemName 物品名称
     * @return 携带该物品时返回 true，否则返回 false
     */
    public boolean hasItem(String itemName)
    {
        return inventory.containsKey(itemName);
    }

    /**
     * 计算玩家随身物品总重量。
     * @return 总重量
     */
    public int getTotalWeight()
    {
        int totalWeight = 0;
        for (Item item : inventory.values()) {
            totalWeight += item.getWeight();
        }
        return totalWeight;
    }

    /**
     * 将物品加入玩家背包，若超过负重上限则拒绝。
     * @param item 待加入的物品
     * @return 成功加入返回 true，超过上限返回 false
     */
    public boolean addItem(Item item)
    {
        if (getTotalWeight() + item.getWeight() > capacity) {
            return false;
        }
        inventory.put(item.getName(), item);
        return true;
    }

    /**
     * 从玩家背包移除指定物品。
     * @param itemName 物品名称
     * @return 被移除的物品，不存在时返回 null
     */
    public Item removeItem(String itemName)
    {
        return inventory.remove(itemName);
    }

    /**
     * 增加玩家负重上限。
     * @param amount 增加的重量
     */
    public void increaseCapacity(int amount)
    {
        capacity += amount;
    }
}
