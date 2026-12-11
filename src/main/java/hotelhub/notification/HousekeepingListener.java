package hotelhub.notification;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.HousekeepingTask;
import hotelhub.repository.HousekeepingRepository;
public final class HousekeepingListener implements BookingListener {
    private final HousekeepingRepository tasks;
    public HousekeepingListener(HousekeepingRepository tasks) { this.tasks=tasks; }
    public void onEvent(BookingEvent event) {
        if(event.action() == BookingAction.CHECK_OUT) { tasks.save(new HousekeepingTask(event.booking().id(),event.booking().room().number(),false)); System.out.println("[HOUSEKEEPING] Clean room "+event.booking().room().number()); }
        if(event.action() == BookingAction.UNDO_CHECK_OUT) tasks.remove(event.booking().id());
    }
}
