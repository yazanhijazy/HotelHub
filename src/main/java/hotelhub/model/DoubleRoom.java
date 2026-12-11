package hotelhub.model;

import java.math.*;
import java.time.*;
import java.util.*;
public final class DoubleRoom extends Room {
    public DoubleRoom(int number, RoomStatus status) { super(number,status); }
    public BigDecimal charges(long nights) { BigDecimal roomRate = new BigDecimal("80");
        BigDecimal breakfast = new BigDecimal("10");
        return roomRate.add(breakfast).multiply(BigDecimal.valueOf(nights)); }
    public String type() { return "DOUBLE"; }
}
