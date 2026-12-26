package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintStream;
import java.io.Serializable;
import java.util.ArrayList;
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
    private PrintStream output;

    /**
     * 创建游戏并初始化内部数据和解析器.
     */
    public Game()
    {
        this(new World(new Random()), "Player", System.in, null);
    }

    /**
     * 使用指定随机数生成器创建游戏.
     * @param random 随机数生成器
     */
    Game(Random random)
    {
        this(new World(random), "Player", System.in, null);
    }

    /**
     * 在共享世界中创建指定玩家的游戏会话。
     * @param world 共享世界
     * @param playerName 玩家名称
     */
    public Game(World world, String playerName)
    {
        this(world, playerName, System.in, null);
    }

    /**
     * 创建使用指定输入流和输出流的游戏。
     * @param input 输入流
     * @param output 输出流，为 null 时使用 System.out
     */
    public Game(InputStream input, PrintStream output)
    {
        this(new World(new Random()), "Player", input, output);
    }

    /**
     * 创建使用指定世界、玩家、输入流和输出流的游戏会话。
     * @param world 共享世界
     * @param playerName 玩家名称
     * @param input 输入流
     * @param output 输出流，为 null 时使用 System.out
     */
    public Game(World world, String playerName, InputStream input, PrintStream output)
    {
        this.random = world.getRandom();
        rooms = world.getRooms();
        startRoom = world.getStartRoom();
        player = new Player(playerName, startRoom, 10);
        this.output = output;
        createCommandHandlers();
        parser = new Parser(commandHandlers.keySet(), input, output);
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
        println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        println();
        println("Welcome to the World of Zuul!");
        println("World of Zuul is a new, incredibly boring adventure game.");
        println("Find the key, enter the office, take the diploma, and return to the entrance.");
        println("Type 'help' if you need help.");
        println();
        println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令.
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false.
     */
    boolean processCommand(Command command)
    {
        if(command.isUnknown()) {
            println("I don't know what you mean...");
            return false;
        }

        CommandHandler handler = commandHandlers.get(command.getCommandWord());
        if (handler == null) {
            println("I don't know what you mean...");
            return false;
        }

        boolean finished = handler.execute(this, command);
        if (!finished) {
            finished = checkWin();
        }
        return finished;
    }

    /**
     * 解析并执行一行命令，供图形界面或网络模式使用。
     * @param line 用户输入的一行文本
     * @return 游戏结束时返回 true
     */
    public boolean processLine(String line)
    {
        return processCommand(parser.parse(line));
    }

    /**
     * 判断玩家是否已经完成游戏目标.
     * @return 完成目标时返回 true
     */
    private boolean checkWin()
    {
        if (player.getCurrentRoom() == startRoom && player.hasItem("diploma")) {
            println("You have completed your task. You win!");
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
        println("You are lost. You are alone. You wander");
        println("around at the university.");
        println();
        println("Your command words are:");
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
            println("Go where?");
            return;
        }

        String direction = normalizeDirection(command.getSecondWord());

        // Try to leave current room.
        Room currentRoom = player.getCurrentRoom();
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            println("There is no door!");
            return;
        }

        if (currentRoom.isLocked(direction)) {
            String requiredItem = currentRoom.getRequiredItem(direction);
            if (!player.hasItem(requiredItem)) {
                println("The door is locked.");
                return;
            }
            currentRoom.unlockExit(direction);
            println("You unlock the door with the " + requiredItem + ".");
        }

        Room destination = nextRoom;
        if (destination instanceof TeleportRoom) {
            destination = ((TeleportRoom) destination).chooseDestination(random);
            println("You are teleported to another room.");
        }

        player.moveTo(destination);
        println(player.getCurrentRoom().getLongDescription());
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
        println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行take指令，从当前房间拾取物品.
     * @param command 用户输入的take命令
     */
    void takeItem(Command command)
    {
        if (!command.hasSecondWord()) {
            println("Take what?");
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
            println("There is no " + itemName + " here.");
            return;
        }
        if (!player.addItem(item)) {
            println("You cannot carry that much.");
            return;
        }

        room.removeItem(itemName);
        println("You take the " + itemName + ".");
    }

    /**
     * 拾取当前房间中能携带的物品.
     */
    private void takeAllItems()
    {
        Room room = player.getCurrentRoom();
        if (room.getVisibleItems().isEmpty()) {
            println("There is nothing to take.");
            return;
        }

        for (Item item : new ArrayList<>(room.getVisibleItems())) {
            if (player.addItem(item)) {
                room.removeItem(item.getName());
                println("You take the " + item.getName() + ".");
            }
            else {
                println("You cannot carry the " + item.getName() + ".");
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
            println("Drop what?");
            return;
        }

        String itemName = command.getSecondWord();
        if ("all".equals(itemName)) {
            dropAllItems();
            return;
        }

        Item item = player.removeItem(itemName);
        if (item == null) {
            println("You don't have " + itemName + ".");
            return;
        }

        player.getCurrentRoom().addItem(item);
        println("You drop the " + itemName + ".");
    }

    /**
     * 丢弃玩家携带的全部物品.
     */
    private void dropAllItems()
    {
        if (player.getItems().isEmpty()) {
            println("You have nothing to drop.");
            return;
        }

        for (Item item : new ArrayList<>(player.getItems())) {
            player.removeItem(item.getName());
            player.getCurrentRoom().addItem(item);
        }
        println("You drop all your items.");
    }

    /**
     * 执行items指令，显示房间和玩家背包中的物品.
     */
    void showItems()
    {
        Room room = player.getCurrentRoom();
        println("Room items:");
        if (room.getVisibleItems().isEmpty()) {
            println("  none");
        }
        else {
            for (Item item : room.getVisibleItems()) {
                println("  " + item);
            }
        }
        println("Room total weight: " + room.getVisibleTotalWeight());
        println("Your items:");
        if (player.getItems().isEmpty()) {
            println("  none");
        }
        else {
            for (Item item : player.getItems()) {
                println("  " + item);
            }
        }
        println("Your total weight: " + player.getTotalWeight() + "/" + player.getCapacity());
    }

    /**
     * 执行eat指令，吃下魔法饼干并增加负重上限.
     * @param command 用户输入的eat命令
     */
    void eatItem(Command command)
    {
        if (!command.hasSecondWord()) {
            println("Eat what?");
            return;
        }

        String itemName = command.getSecondWord();
        if (!"cookie".equals(itemName)) {
            println("You cannot eat that.");
            return;
        }
        if (!player.hasItem(itemName)) {
            println("You don't have a cookie.");
            return;
        }

        player.removeItem(itemName);
        player.increaseCapacity(5);
        println("You eat the magic cookie. Your carrying capacity is now "
                + player.getCapacity() + ".");
    }

    /**
     * 执行back指令，返回上一个房间.
     */
    void goBack()
    {
        if (player.goBack()) {
            println(player.getCurrentRoom().getLongDescription());
        }
        else {
            println("You cannot go back.");
        }
    }

    /**
     * 执行talk指令，与当前房间中的 NPC 对话.
     * @param command 用户输入的talk命令
     */
    void talkTo(Command command)
    {
        if (!command.hasSecondWord()) {
            println("Talk to whom?");
            return;
        }

        String npcName = command.getSecondWord();
        Npc npc = player.getCurrentRoom().getNpc(npcName);
        if (npc == null) {
            println("There is no " + npcName + " here.");
            return;
        }
        println(npc.getDialogue());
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
            println("You find nothing.");
            return;
        }

        println("You find:");
        for (Item item : foundItems) {
            println("  " + item);
        }
    }

    /**
     * 执行map指令，显示玩家已经访问过的房间.
     */
    void showMap()
    {
        println("Visited rooms:");
        for (Room room : player.getVisitedRooms()) {
            if (room == player.getCurrentRoom()) {
                println("  " + room.getName() + " (current)");
            }
            else {
                println("  " + room.getName());
            }
        }
    }

    /**
     * 将当前游戏状态保存到默认存档文件.
     */
    void saveGame()
    {
        if (saveGame(new File(SAVE_FILE))) {
            println("Game saved.");
        }
        else {
            println("Unable to save game.");
        }
    }

    /**
     * 从默认存档文件读取游戏状态.
     */
    void loadGame()
    {
        if (loadGame(new File(SAVE_FILE))) {
            println("Game loaded.");
            println(player.getCurrentRoom().getLongDescription());
        }
        else {
            println("Unable to load game.");
        }
    }

    /**
     * 将当前游戏状态序列化为字节数组，供数据库保存。
     * @return 序列化后的状态；失败时返回 null
     */
    public byte[] saveState()
    {
        try (ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                ObjectOutputStream output = new ObjectOutputStream(buffer)) {
            output.writeObject(new GameState(player, rooms, random));
            return buffer.toByteArray();
        }
        catch (IOException e) {
            return null;
        }
    }

    /**
     * 从字节数组恢复游戏状态。
     * @param stateBytes 序列化后的状态
     * @return 恢复成功时返回 true
     */
    public boolean loadState(byte[] stateBytes)
    {
        if (stateBytes == null) {
            return false;
        }
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(stateBytes))) {
            Object object = input.readObject();
            if (!(object instanceof GameState)) {
                return false;
            }
            applyState((GameState) object);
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
     * 将读取到的状态应用到当前游戏。
     * @param state 游戏状态
     */
    private void applyState(GameState state)
    {
        player = state.player;
        rooms = state.rooms;
        startRoom = rooms.get("outside");
        random = state.random;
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
            applyState((GameState) object);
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
     * 获取当前游戏使用的输出流。
     * @return 输出流，为 null 时表示使用 System.out
     */
    PrintStream getOutput()
    {
        return output;
    }

    /**
     * 设置当前游戏使用的输出流。
     * @param output 输出流，为 null 时使用 System.out
     */
    void setOutput(PrintStream output)
    {
        this.output = output;
        if (parser != null) {
            parser.setOutput(output);
        }
    }

    /**
     * 输出一行文本到当前输出流。
     * @param message 输出文本
     */
    private void println(String message)
    {
        (output == null ? System.out : output).println(message);
    }

    /**
     * 输出一个空行到当前输出流。
     */
    private void println()
    {
        (output == null ? System.out : output).println();
    }

    /**
     * 获取当前玩家对象。
     * @return 玩家对象
     */
    public Player getPlayer()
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
            println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}