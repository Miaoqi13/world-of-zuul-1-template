package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
}
