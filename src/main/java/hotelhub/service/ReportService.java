package hotelhub.service;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
import hotelhub.model.DateRange;
import hotelhub.model.Money;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.RoomRepository;
import java.nio.file.*;
import java.io.IOException;
public final class ReportService {
    private final BookingRepository bookings; private final RoomRepository rooms;
    public ReportService(BookingRepository bookings,RoomRepository rooms) { this.bookings=bookings; this.rooms=rooms; }
    public String report(YearMonth month) {
        DateRange period=new DateRange(month.atDay(1),month.plusMonths(1).atDay(1));
        long nights=0; BigDecimal revenue=BigDecimal.ZERO;
        for(Booking b:bookings.all()) {
            if(b.reservesRoom()) nights+=b.dates().overlapNights(period);
            // Attribute the paid total and its refund to the same arrival month.
            if (b.paid() && YearMonth.from(b.dates().start()).equals(month)) {
                revenue = revenue.add(b.total().amount()).subtract(b.refund().amount());
            }
        }
        long capacity=(long)rooms.all().size()*month.lengthOfMonth();
        BigDecimal occupancy=capacity==0?BigDecimal.ZERO.setScale(2):BigDecimal.valueOf(nights).multiply(new BigDecimal("100")).divide(BigDecimal.valueOf(capacity),2,RoundingMode.HALF_UP);
        return "MONTHLY REPORT "+month+"\nBooked room-nights: "+nights+" / "+capacity+"\nOccupancy: "+occupancy+"%\nRevenue: "+new Money(revenue);
    }
    public void export(YearMonth month,Path path) throws IOException { String text=report(month); Files.writeString(path,text+System.lineSeparator()); System.out.println(text); }
}
