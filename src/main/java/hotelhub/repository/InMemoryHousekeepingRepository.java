package hotelhub.repository;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.HousekeepingTask;
public final class InMemoryHousekeepingRepository implements HousekeepingRepository {
    private final Map<Integer,HousekeepingTask> tasks=new LinkedHashMap<>();
    public void save(HousekeepingTask task) { tasks.put(task.bookingId(),task); }
    public void remove(int bookingId) { tasks.remove(bookingId); }
    public HousekeepingTask find(int bookingId) { return tasks.get(bookingId); }
    public List<HousekeepingTask> all() { return List.copyOf(tasks.values()); }
}
