package hotelhub.model;

import java.math.*;
import java.time.*;
import java.util.*;
public final class SingleRoom extends Room {
    public SingleRoom(int number, RoomStatus status) { super(number,status); }
    public BigDecimal charges(long nights) { return new BigDecimal("50").multiply(BigDecimal.valueOf(nights)); }
    public String type() { return "SINGLE"; }
}
