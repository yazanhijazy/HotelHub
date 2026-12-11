package hotelhub.repository;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.HousekeepingTask;
public interface HousekeepingRepository {
    void save(HousekeepingTask task); void remove(int bookingId); HousekeepingTask find(int bookingId); List<HousekeepingTask> all();
}
