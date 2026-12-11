package hotelhub.factory;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.DoubleRoom;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
public final class DoubleRoomCreator extends RoomCreator {
    public Room createRoom(int number, RoomStatus status) { return new DoubleRoom(number,status); }
}
