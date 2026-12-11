package hotelhub.factory;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
public abstract class RoomCreator {
    public abstract Room createRoom(int number, RoomStatus status);
}
