package hotelhub.model;

import java.math.*;
import java.time.*;
import java.util.*;
public final class SuiteRoom extends Room {
    public SuiteRoom(int number, RoomStatus status) { super(number,status); }
    public BigDecimal charges(long nights) { BigDecimal roomRate = new BigDecimal("150");
        BigDecimal butlerService = new BigDecimal("30");
        BigDecimal welcomeBasket = new BigDecimal("25");
        return roomRate.add(butlerService).multiply(BigDecimal.valueOf(nights)).add(welcomeBasket); }
    public String type() { return "SUITE"; }
}
