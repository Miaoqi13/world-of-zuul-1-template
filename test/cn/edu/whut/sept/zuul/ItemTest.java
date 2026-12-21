package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ItemTest
{
    @Test
    void storesItemFields()
    {
        Item item = new Item("book", "a programming book", 2);

        assertEquals("book", item.getName());
        assertEquals("a programming book", item.getDescription());
        assertEquals(2, item.getWeight());
    }

    @Test
    void formatsItemForDisplay()
    {
        Item item = new Item("book", "a programming book", 2);

        assertEquals("book (a programming book, weight 2)", item.toString());
    }
}
