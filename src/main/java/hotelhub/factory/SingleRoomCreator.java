package hotelhub.factory;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
import hotelhub.model.SingleRoom;
public final class SingleRoomCreator extends RoomCreator {
    public Room createRoom(int number, RoomStatus status) { return new SingleRoom(number,status); }
}
