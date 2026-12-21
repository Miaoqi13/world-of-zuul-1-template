package cn.edu.whut.sept.zuul;

/**
 * 该类表示游戏中的一件物品，保存名称、描述和重量。
 */
public class Item
{
    private String name;
    private String description;
    private int weight;

    /**
     * 创建一件物品。
     * @param name 物品名称
     * @param description 物品描述
     * @param weight 物品重量
     */
    public Item(String name, String description, int weight)
    {
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 获取物品名称。
     * @return 物品名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取物品描述。
     * @return 物品描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 获取物品重量。
     * @return 物品重量
     */
    public int getWeight()
    {
        return weight;
    }

    /**
     * 返回物品的显示文本。
     * @return 包含名称、描述和重量的字符串
     */
    @Override
    public String toString()
    {
        return name + " (" + description + ", weight " + weight + ")";
    }
}
