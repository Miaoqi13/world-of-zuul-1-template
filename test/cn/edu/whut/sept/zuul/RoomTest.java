package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoomTest
{
    @Test
    void returnsShortDescription()
    {
        Room room = new Room("in a lecture theater");

        assertEquals("in a lecture theater", room.getShortDescription());
    }

    @Test
    void returnsExit()
    {
        Room room = new Room("in a lecture theater");
        Room outside = new Room("outside");

        room.setExit("west", outside);

        assertEquals(outside, room.getExit("west"));
        assertNull(room.getExit("east"));
    }

    @Test
    void longDescriptionContainsExit()
    {
        Room room = new Room("in a lecture theater");
        Room outside = new Room("outside");
        room.setExit("west", outside);

        String description = room.getLongDescription();

        assertTrue(description.contains("in a lecture theater"));
        assertTrue(description.contains("Exits:"));
        assertTrue(description.contains("west"));
    }

    @Test
    void storesAndRemovesItems()
    {
        Room room = new Room("in a computing lab");
        Item item = new Item("book", "a programming book", 2);

        room.addItem(item);

        assertTrue(room.hasItem("book"));
        assertEquals(item, room.getItem("book"));
        assertEquals(1, room.getItems().size());
        assertEquals(2, room.getTotalWeight());

        assertEquals(item, room.removeItem("book"));
        assertFalse(room.hasItem("book"));
        assertNull(room.getItem("book"));
    }

    @Test
    void longDescriptionContainsItem()
    {
        Room room = new Room("in a computing lab");
        room.addItem(new Item("book", "a programming book", 2));

        String description = room.getLongDescription();

        assertTrue(description.contains("Items:"));
        assertTrue(description.contains("book"));
        assertTrue(description.contains("a programming book"));
        assertTrue(description.contains("Total weight: 2"));
    }
}
