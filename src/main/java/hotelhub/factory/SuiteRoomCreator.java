package hotelhub.factory;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
import hotelhub.model.SuiteRoom;
public final class SuiteRoomCreator extends RoomCreator {
    public Room createRoom(int number, RoomStatus status) { return new SuiteRoom(number,status); }
}
