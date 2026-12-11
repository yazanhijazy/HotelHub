package hotelhub.notification;

import java.math.*;
import java.time.*;
import java.util.*;
public final class SmsListener implements BookingListener {
    private final List<String> messages=new ArrayList<>();
    public void onEvent(BookingEvent event) { if(event.booking().guest().hasPhone()) { String message="[SMS] "+event.booking().guest().phone()+": booking "+event.booking().id()+" "+event.action()+" -> "+event.current(); messages.add(message); System.out.println(message); } }
    public List<String> messages() { return List.copyOf(messages); }
}
