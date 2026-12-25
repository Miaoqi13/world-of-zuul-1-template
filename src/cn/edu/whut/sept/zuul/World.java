package cn.edu.whut.sept.zuul;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/**
 * 世界类，保存全部房间、起始房间和世界级随机数生成器。
 */
public class World
{
    private Map<String, Room> rooms;
    private Room startRoom;
    private Random random;

    /**
     * 创建默认世界并初始化房间、出口、物品和 NPC。
     * @param random 随机数生成器
     */
    public World(Random random)
    {
        this.random = random;
        rooms = new LinkedHashMap<>();

        Room outside = new Room("outside", "outside the main entrance of the university");
        Room theater = new Room("theater", "in a lecture theater");
        Room pub = new Room("pub", "in the campus pub");
        Room lab = new Room("lab", "in a computing lab");
        Room office = new Room("office", "in the computing admin office");
        TeleportRoom portal = new TeleportRoom("portal", "in a room with a strange portal");

        rooms.put("outside", outside);
        rooms.put("theater", theater);
        rooms.put("pub", pub);
        rooms.put("lab", lab);
        rooms.put("office", office);
        rooms.put("portal", portal);

        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);
        theater.setExit("north", portal);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);
        lab.lockExit("east", "key");

        office.setExit("west", lab);

        portal.setDestinations(Arrays.asList(outside, pub, lab, office));

        theater.addItem(new Item("chalk", "a piece of chalk", 1));
        theater.addItem(new Item("coin", "a gold coin", 1, true));
        pub.addItem(new Item("key", "an office key", 1));
        lab.addItem(new Item("book", "a programming book", 2));
        office.addItem(new Item("folder", "a document folder", 1));
        office.addItem(new Item("diploma", "a graduation diploma", 1));

        pub.addNpc(new Npc("guide", "The office door is locked. The key is somewhere in this pub."));

        Room[] cookieRooms = {theater, pub, lab, office};
        cookieRooms[random.nextInt(cookieRooms.length)]
                .addItem(new Item("cookie", "a magic cookie", 1));

        startRoom = outside;
    }

    /**
     * 获取所有房间。
     * @return 房间名称到房间对象的映射
     */
    public Map<String, Room> getRooms()
    {
        return rooms;
    }

    /**
     * 获取起始房间。
     * @return 起始房间
     */
    public Room getStartRoom()
    {
        return startRoom;
    }

    /**
     * 获取世界使用的随机数生成器。
     * @return 随机数生成器
     */
    public Random getRandom()
    {
        return random;
    }
}
