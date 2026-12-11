package hotelhub.notification;

import java.math.*;
import java.time.*;
import java.util.*;
public final class EventPublisher {
    private final List<BookingListener> listeners=new ArrayList<>();
    public EventPublisher(List<BookingListener> listeners) { this.listeners.addAll(listeners); }
    public void subscribe(BookingListener listener) { listeners.add(Objects.requireNonNull(listener)); }
    public void publish(BookingEvent event) { for(BookingListener listener:List.copyOf(listeners)) listener.onEvent(event); }
}
