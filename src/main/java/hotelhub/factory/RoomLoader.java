package hotelhub.factory;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Room;
import hotelhub.model.RoomStatus;
import hotelhub.error.HotelException;
import java.nio.file.*;
import java.io.IOException;
public final class RoomLoader {
    private final Map<String,RoomCreator> creators;
    public RoomLoader(Map<String,RoomCreator> creators) { this.creators=Map.copyOf(creators); }
    public List<Room> load(Path path) throws IOException {
        List<Room> rooms=new ArrayList<>(); Set<Integer> seen=new HashSet<>();
        for (String line:Files.readAllLines(path)) {
            line=line.trim(); if(line.isEmpty() || line.startsWith("#")) continue;
            String[] parts=line.split(";",-1);
            if(parts.length<2 || parts.length>3) throw new HotelException("Invalid room row: "+line);
            RoomCreator creator=creators.get(parts[0].trim().toUpperCase(Locale.ROOT));
            if(creator==null) throw new HotelException("Unknown room type: "+parts[0]);
            int number=Integer.parseInt(parts[1].trim());
            if(!seen.add(number)) throw new HotelException("Duplicate room: "+number);
            RoomStatus status=parts.length==3 ? RoomStatus.valueOf(parts[2].trim()) : RoomStatus.AVAILABLE;
            rooms.add(creator.createRoom(number,status));
        }
        return List.copyOf(rooms);
    }
}
