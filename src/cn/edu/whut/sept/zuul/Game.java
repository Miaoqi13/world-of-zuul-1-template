package cn.edu.whut.sept.zuul;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game
{
    private static final String SAVE_FILE = "zuul-save.dat";

    private Parser parser;
    private Player player;
    private Map<String, CommandHandler> commandHandlers;
    private Map<String, Room> rooms;
    private Room startRoom;
    private Random random;

    /**
     * 创建游戏并初始化内部数据和解析器.
     */
    public Game()
    {
        this(new Random());
    }

    /**
     * 使用指定随机数生成器创建游戏.
     * @param random 随机数生成器
     */
    Game(Random random)
    {
        this.random = random;
        startRoom = createRooms();
        player = new Player("Player", startRoom, 10);
        createCommandHandlers();
        parser = new Parser(commandHandlers.keySet());
    }

    /**
     * 创建各命令对应的处理器.
     */
    private void createCommandHandlers()
    {
        commandHandlers = new LinkedHashMap<>();
        commandHandlers.put("go", new GoHandler());
        commandHandlers.put("quit", new QuitHandler());
        commandHandlers.put("help", new HelpHandler());
        commandHandlers.put("look", new LookHandler());
        commandHandlers.put("take", new TakeHandler());
        commandHandlers.put("drop", new DropHandler());
        commandHandlers.put("items", new ItemsHandler());
        commandHandlers.put("eat", new EatHandler());
        commandHandlers.put("back", new BackHandler());
        commandHandlers.put("talk", new TalkHandler());
        commandHandlers.put("search", new SearchHandler());
        commandHandlers.put("map", new MapHandler());
        commandHandlers.put("save", new SaveHandler());
        commandHandlers.put("load", new LoadHandler());
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     * @return 起始房间
     */
    private Room createRooms()
    {
        Room outside, theater, pub, lab, office;
        TeleportRoom portal;

        // create the rooms
        outside = new Room("outside", "outside the main entrance of the university");
        theater = new Room("theater", "in a lecture theater");
        pub = new Room("pub", "in the campus pub");
        lab = new Room("lab", "in a computing lab");
        office = new Room("office", "in the computing admin office");
        portal = new TeleportRoom("portal", "in a room with a strange portal");

        rooms = new LinkedHashMap<>();
        rooms.put("outside", outside);
        rooms.put("theater", theater);
        rooms.put("pub", pub);
        rooms.put("lab", lab);
        rooms.put("office", office);
        rooms.put("portal", portal);

        // initialise room exits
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

        return outside;
    }

    /**
     *  游戏主控循环，直到用户输入退出命令后结束整个程序.
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Find the key, enter the office, take the diploma, and return to the entrance.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令.
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false.
     */
    boolean processCommand(Command command)
    {
        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        CommandHandler handler = commandHandlers.get(command.getCommandWord());
        if (handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        boolean finished = handler.execute(this, command);
        if (!finished) {
            finished = checkWin();
        }
        return finished;
    }

    /**
     * 判断玩家是否已经完成游戏目标.
     * @return 完成目标时返回 true
     */
    private boolean checkWin()
    {
        if (player.getCurrentRoom() == startRoom && player.hasItem("diploma")) {
            System.out.println("You have completed your task. You win!");
            return true;
        }
        return false;
    }

    // implementations of user commands:

    /**
     * 执行help指令，在终端打印游戏帮助信息.
     * 此处会输出游戏中用户可以输入的命令列表
     */
    void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行go指令，向房间的指定方向出口移动，如果该出口连接了另一个房间，则会进入该房间，
     * 否则打印输出错误提示信息.
     *
     * @param command 用户输入的go命令，其第二个单词表示移动方向
     */
    void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            System.out.println("Go where?");
            return;
        }

        String direction = normalizeDirection(command.getSecondWord());

        // Try to leave current room.
        Room currentRoom = player.getCurrentRoom();
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
            return;
        }

        if (currentRoom.isLocked(direction)) {
            String requiredItem = currentRoom.getRequiredItem(direction);
            if (!player.hasItem(requiredItem)) {
                System.out.println("The door is locked.");
                return;
            }
            currentRoom.unlockExit(direction);
            System.out.println("You unlock the door with the " + requiredItem + ".");
        }

        Room destination = nextRoom;
        if (destination instanceof TeleportRoom) {
            destination = ((TeleportRoom) destination).chooseDestination(random);
            System.out.println("You are teleported to another room.");
        }

        player.moveTo(destination);
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 将方向缩写转换为完整方向.
     * @param direction 用户输入的方向
     * @return 完整方向
     */
    private String normalizeDirection(String direction)
    {
        if ("n".equals(direction)) {
            return "north";
        }
        if ("s".equals(direction)) {
            return "south";
        }
        if ("e".equals(direction)) {
            return "east";
        }
        if ("w".equals(direction)) {
            return "west";
        }
        return direction;
    }

    /**
     * 执行look指令，显示当前房间的完整描述.
     */
    void look()
    {
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行take指令，从当前房间拾取物品.
     * @param command 用户输入的take命令
     */
    void takeItem(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Take what?");
            return;
        }

        String itemName = command.getSecondWord();
        if ("all".equals(itemName)) {
            takeAllItems();
            return;
        }

        Room room = player.getCurrentRoom();
        Item item = room.getItem(itemName);
        if (item == null || item.isHidden()) {
            System.out.println("There is no " + itemName + " here.");
            return;
        }
        if (!player.addItem(item)) {
            System.out.println("You cannot carry that much.");
            return;
        }

        room.removeItem(itemName);
        System.out.println("You take the " + itemName + ".");
    }

    /**
     * 拾取当前房间中能携带的物品.
     */
    private void takeAllItems()
    {
        Room room = player.getCurrentRoom();
        if (room.getVisibleItems().isEmpty()) {
            System.out.println("There is nothing to take.");
            return;
        }

        for (Item item : new ArrayList<>(room.getVisibleItems())) {
            if (player.addItem(item)) {
                room.removeItem(item.getName());
                System.out.println("You take the " + item.getName() + ".");
            }
            else {
                System.out.println("You cannot carry the " + item.getName() + ".");
            }
        }
    }

    /**
     * 执行drop指令，将物品放回当前房间.
     * @param command 用户输入的drop命令
     */
    void dropItem(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return;
        }

        String itemName = command.getSecondWord();
        if ("all".equals(itemName)) {
            dropAllItems();
            return;
        }

        Item item = player.removeItem(itemName);
        if (item == null) {
            System.out.println("You don't have " + itemName + ".");
            return;
        }

        player.getCurrentRoom().addItem(item);
        System.out.println("You drop the " + itemName + ".");
    }

    /**
     * 丢弃玩家携带的全部物品.
     */
    private void dropAllItems()
    {
        if (player.getItems().isEmpty()) {
            System.out.println("You have nothing to drop.");
            return;
        }

        for (Item item : new ArrayList<>(player.getItems())) {
            player.removeItem(item.getName());
            player.getCurrentRoom().addItem(item);
        }
        System.out.println("You drop all your items.");
    }

    /**
     * 执行items指令，显示房间和玩家背包中的物品.
     */
    void showItems()
    {
        Room room = player.getCurrentRoom();
        System.out.println("Room items:");
        if (room.getVisibleItems().isEmpty()) {
            System.out.println("  none");
        }
        else {
            for (Item item : room.getVisibleItems()) {
                System.out.println("  " + item);
            }
        }
        System.out.println("Room total weight: " + room.getVisibleTotalWeight());
        System.out.println("Your items:");
        if (player.getItems().isEmpty()) {
            System.out.println("  none");
        }
        else {
            for (Item item : player.getItems()) {
                System.out.println("  " + item);
            }
        }
        System.out.println("Your total weight: " + player.getTotalWeight() + "/" + player.getCapacity());
    }

    /**
     * 执行eat指令，吃下魔法饼干并增加负重上限.
     * @param command 用户输入的eat命令
     */
    void eatItem(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Eat what?");
            return;
        }

        String itemName = command.getSecondWord();
        if (!"cookie".equals(itemName)) {
            System.out.println("You cannot eat that.");
            return;
        }
        if (!player.hasItem(itemName)) {
            System.out.println("You don't have a cookie.");
            return;
        }

        player.removeItem(itemName);
        player.increaseCapacity(5);
        System.out.println("You eat the magic cookie. Your carrying capacity is now "
                + player.getCapacity() + ".");
    }

    /**
     * 执行back指令，返回上一个房间.
     */
    void goBack()
    {
        if (player.goBack()) {
            System.out.println(player.getCurrentRoom().getLongDescription());
        }
        else {
            System.out.println("You cannot go back.");
        }
    }

    /**
     * 执行talk指令，与当前房间中的 NPC 对话.
     * @param command 用户输入的talk命令
     */
    void talkTo(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Talk to whom?");
            return;
        }

        String npcName = command.getSecondWord();
        Npc npc = player.getCurrentRoom().getNpc(npcName);
        if (npc == null) {
            System.out.println("There is no " + npcName + " here.");
            return;
        }
        System.out.println(npc.getDialogue());
    }

    /**
     * 执行search指令，查找当前房间中的隐藏物品.
     */
    void searchRoom()
    {
        ArrayList<Item> foundItems = new ArrayList<>();
        for (Item item : player.getCurrentRoom().getItems()) {
            if (item.isHidden()) {
                item.setHidden(false);
                foundItems.add(item);
            }
        }

        if (foundItems.isEmpty()) {
            System.out.println("You find nothing.");
            return;
        }

        System.out.println("You find:");
        for (Item item : foundItems) {
            System.out.println("  " + item);
        }
    }

    /**
     * 执行map指令，显示玩家已经访问过的房间.
     */
    void showMap()
    {
        System.out.println("Visited rooms:");
        for (Room room : player.getVisitedRooms()) {
            if (room == player.getCurrentRoom()) {
                System.out.println("  " + room.getName() + " (current)");
            }
            else {
                System.out.println("  " + room.getName());
            }
        }
    }

    /**
     * 将当前游戏状态保存到默认存档文件.
     */
    void saveGame()
    {
        if (saveGame(new File(SAVE_FILE))) {
            System.out.println("Game saved.");
        }
        else {
            System.out.println("Unable to save game.");
        }
    }

    /**
     * 从默认存档文件读取游戏状态.
     */
    void loadGame()
    {
        if (loadGame(new File(SAVE_FILE))) {
            System.out.println("Game loaded.");
            System.out.println(player.getCurrentRoom().getLongDescription());
        }
        else {
            System.out.println("Unable to load game.");
        }
    }

    /**
     * 将当前游戏状态写入指定文件。
     * @param file 存档文件
     * @return 保存成功时返回 true
     */
    boolean saveGame(File file)
    {
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(file))) {
            output.writeObject(new GameState(player, rooms, random));
            return true;
        }
        catch (IOException e) {
            return false;
        }
    }

    /**
     * 从指定文件读取游戏状态。
     * @param file 存档文件
     * @return 读取成功时返回 true
     */
    boolean loadGame(File file)
    {
        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(file))) {
            Object object = input.readObject();
            if (!(object instanceof GameState)) {
                return false;
            }
            GameState state = (GameState) object;
            player = state.player;
            rooms = state.rooms;
            startRoom = rooms.get("outside");
            random = state.random;
            return true;
        }
        catch (IOException e) {
            return false;
        }
        catch (ClassNotFoundException e) {
            return false;
        }
    }

    /**
     * 保存和读取游戏时使用的数据对象。
     */
    private static class GameState implements Serializable
    {
        private static final long serialVersionUID = 1L;

        private final Player player;
        private final Map<String, Room> rooms;
        private final Random random;

        GameState(Player player, Map<String, Room> rooms, Random random)
        {
            this.player = player;
            this.rooms = rooms;
            this.random = random;
        }
    }

    /**
     * 获取当前玩家对象。
     * @return 玩家对象
     */
    Player getPlayer()
    {
        return player;
    }

    /**
     * 执行Quit指令，用户退出游戏。如果用户在命令中输入了其他参数，则进一步询问用户是否真的退出.
     *
     * @param command 用户输入的quit命令
     * @return 如果游戏需要退出则返回true，否则返回false.
     */
    boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}