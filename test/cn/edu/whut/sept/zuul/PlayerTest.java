package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerTest
{
    private final Room room = new Room("in a lecture theater");

    @Test
    void storesPlayerInfo()
    {
        Player player = new Player("Player", room, 10);

        assertEquals("Player", player.getName());
        assertEquals(room, player.getCurrentRoom());
        assertEquals(10, player.getCapacity());
        assertTrue(player.getItems().isEmpty());
    }

    @Test
    void movesToAnotherRoomAndBack()
    {
        Player player = new Player("Player", room, 10);
        Room office = new Room("in the computing admin office");

        player.moveTo(office);
        assertEquals(office, player.getCurrentRoom());
        assertTrue(player.getVisitedRooms().contains(room));
        assertTrue(player.getVisitedRooms().contains(office));

        assertTrue(player.goBack());
        assertEquals(room, player.getCurrentRoom());
        assertFalse(player.goBack());
    }

    @Test
    void addsItemWithinCapacity()
    {
        Player player = new Player("Player", room, 10);
        Item book = new Item("book", "a programming book", 5);

        assertTrue(player.addItem(book));
        assertTrue(player.hasItem("book"));
        assertEquals(book, player.getItem("book"));
        assertEquals(5, player.getTotalWeight());
        assertEquals(1, player.getItems().size());
    }

    @Test
    void rejectsItemExceedingCapacity()
    {
        Player player = new Player("Player", room, 5);
        Item book = new Item("book", "a programming book", 6);

        assertFalse(player.addItem(book));
        assertFalse(player.hasItem("book"));
        assertEquals(0, player.getTotalWeight());
    }

    @Test
    void removesItem()
    {
        Player player = new Player("Player", room, 10);
        Item book = new Item("book", "a programming book", 5);
        player.addItem(book);

        assertEquals(book, player.removeItem("book"));
        assertFalse(player.hasItem("book"));
        assertEquals(0, player.getTotalWeight());
    }

    @Test
    void tracksTotalWeight()
    {
        Player player = new Player("Player", room, 10);
        player.addItem(new Item("chalk", "a piece of chalk", 1));
        player.addItem(new Item("book", "a programming book", 2));

        assertEquals(3, player.getTotalWeight());
    }

    @Test
    void increasesCapacity()
    {
        Player player = new Player("Player", room, 5);
        Item book = new Item("book", "a programming book", 6);
        assertFalse(player.addItem(book));

        player.increaseCapacity(1);

        assertTrue(player.addItem(book));
        assertEquals(6, player.getTotalWeight());
    }
}
