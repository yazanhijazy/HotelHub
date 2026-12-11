package hotelhub.notification;

import java.math.*;
import java.time.*;
import java.util.*;
public final class AuditLog implements BookingListener, AuditTrail {
    private final List<String> entries=new ArrayList<>();
    public void record(String message) { entries.add(message); System.out.println("[AUDIT] "+message); }
    public void onEvent(BookingEvent event) { record(event.date()+" booking "+event.booking().id()+" "+event.action()+" "+event.previous()+" -> "+event.current()); }
    public List<String> entries() { return List.copyOf(entries); }
}
