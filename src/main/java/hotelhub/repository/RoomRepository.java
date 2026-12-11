package hotelhub.repository;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Room;
public interface RoomRepository { Room find(int number); List<Room> all(); }
