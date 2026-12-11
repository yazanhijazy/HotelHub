package hotelhub.repository;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Room;
public final class InMemoryRoomRepository implements RoomRepository {
    private final Map<Integer,Room> rooms=new LinkedHashMap<>();
    public InMemoryRoomRepository(List<Room> initial) { for(Room room:initial) rooms.put(room.number(),room); }
    public Room find(int number) { return rooms.get(number); }
    public List<Room> all() { return List.copyOf(rooms.values()); }
}
