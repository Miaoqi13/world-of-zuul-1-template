package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 传送房间类，进入后随机传送到一个目标房间。
 */
public class TeleportRoom extends Room
{
    private static final long serialVersionUID = 1L;

    private List<Room> destinations;

    /**
     * 创建一个传送房间。
     * @param name 房间名称
     * @param description 房间描述
     */
    public TeleportRoom(String name, String description)
    {
        super(name, description);
        destinations = new ArrayList<>();
    }

    /**
     * 设置传送目标房间。
     * @param destinations 目标房间列表
     */
    public void setDestinations(List<Room> destinations)
    {
        this.destinations = new ArrayList<>(destinations);
    }

    /**
     * 随机选择一个目标房间。
     * @param random 随机数生成器
     * @return 目标房间
     */
    public Room chooseDestination(Random random)
    {
        return destinations.get(random.nextInt(destinations.size()));
    }
}
