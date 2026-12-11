package hotelhub.notification;

import java.math.*;
import java.time.*;
import java.util.*;
public final class EmailListener implements BookingListener {
    private final List<String> messages=new ArrayList<>();
    public void onEvent(BookingEvent event) { String message="[EMAIL] "+event.booking().guest().email()+": booking "+event.booking().id()+" "+event.action()+" -> "+event.current(); messages.add(message); System.out.println(message); }
    public List<String> messages() { return List.copyOf(messages); }
}
