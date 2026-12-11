package hotelhub.service;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.HousekeepingTask;
import hotelhub.model.Room;
import hotelhub.notification.AuditTrail;
import hotelhub.repository.HousekeepingRepository;
import hotelhub.repository.RoomRepository;
import hotelhub.error.HotelException;
public final class HousekeepingService {
    private final HousekeepingRepository tasks; private final RoomRepository rooms; private final AuditTrail audit;
    public HousekeepingService(HousekeepingRepository tasks,RoomRepository rooms,AuditTrail audit) { this.tasks=tasks; this.rooms=rooms; this.audit=audit; }
    public List<HousekeepingTask> tasks() { return tasks.all(); }
    public void clean(int bookingId) {
        HousekeepingTask task = tasks.find(bookingId); if (task == null) throw new HotelException("Task not found");
        if(task.completed()) throw new HotelException("Task already completed");
        Room room = rooms.find(task.roomNumber()); if (room == null) throw new HotelException("Room not found"); room.clean();
        tasks.save(new HousekeepingTask(task.bookingId(),task.roomNumber(),true)); audit.record("CLEAN room "+room.number()+" task "+bookingId);
    }
}
