package hotelhub;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
import hotelhub.model.BookingStatus;
import hotelhub.model.DateRange;
import hotelhub.model.Email;
import hotelhub.model.Guest;
import hotelhub.model.Membership;
import hotelhub.command.CancelBookingCommand;
import hotelhub.command.CheckInCommand;
import hotelhub.command.CheckOutCommand;
import hotelhub.command.CreateBookingCommand;
import hotelhub.error.HotelException;
public final class AcceptanceScenarios {
    private static int passed,failed;
    private static LocalDate d(int month,int day) { return LocalDate.of(2027,month,day); }
    private static Main.App app(LocalDate date) throws Exception { return Main.createApp(date,"PAYFAST"); }
    private static Guest guest(Membership level,String phone) { return new Guest("Ahmad",new Email("ahmad@mail.com"),phone,level); }
    private static Booking book(Main.App a,int room,LocalDate start,int nights,Membership level,boolean bed,boolean pickup,boolean late,String phone) {
        CreateBookingCommand command=new CreateBookingCommand(a.bookings(),guest(level,phone),room,new DateRange(start,start.plusDays(nights)),bed,pickup,late,""); a.history().execute(command); return command.booking();
    }
    private static Booking p1(Main.App a) { return book(a,101,d(3,10),3,Membership.REGULAR,false,false,false,"0591234567"); }
    private static Booking p2(Main.App a) { return book(a,201,d(11,5),2,Membership.SILVER,true,false,false,""); }
    private static Booking p3(Main.App a) { return book(a,301,d(7,1),8,Membership.GOLD,false,true,true,""); }
    private static void check(String code,Object expected,Object actual) { boolean ok=Objects.equals(expected,actual); if(ok) passed++; else failed++; System.out.println("["+(ok?"PASS":"FAIL")+"] "+code+" | expected: "+expected+" | actual: "+actual); }
    private static int countMessages(List<String> messages, int id) {
        int count = 0;
        for (String message : messages) {
            if (message.contains("booking " + id + " ")) { count++; }
        }
        return count;
    }
    private static String revenue(Main.App app, YearMonth month) {
        String report = app.reports().report(month);
        return report.substring(report.lastIndexOf("Revenue: ") + "Revenue: ".length()).trim();
    }
    public static void run() throws Exception {
        passed=0; failed=0; Main.App a=app(d(3,1));
        Booking one=p1(a),two=p2(a),three=p3(a);
        check("P1","174.00",one.total().toString()); check("P2","231.42",two.total().toString()); check("P3","1702.56",three.total().toString());
        a.pricing().setPolicy(a.policies().get("RAMADAN")); Booking four=book(a,202,d(2,15),3,Membership.REGULAR,false,false,false,""); check("P4","266.22",four.total().toString()); check("P5","231.42",two.total().toString());
        a.bookings().pay(one.id()); check("Y1",BookingStatus.CONFIRMED,one.status());
        a.pricing().setPolicy(a.policies().get("STANDARD")); Booking big=book(a,301,d(11,1),20,Membership.REGULAR,false,false,false,"");
        a.payments().setGateway(a.gateways().get("GLOBALPAY")); String decline = "NOT REJECTED";
        try { a.bookings().pay(big.id()); } catch (hotelhub.error.PaymentException e) { decline = "REJECTED"; System.out.println("Expected error: " + e.getMessage()); } check("Y2","3784.50 REJECTED PENDING",big.total()+" "+decline+" "+big.status());
        a.payments().setGateway(a.gateways().get("PAYFAST")); a.bookings().pay(big.id()); check("Y3",BookingStatus.CONFIRMED,big.status());
        String[] amounts={"174.00","87.00","0.00"}; int[] days={1,6,9};
        for(int i=0;i<3;i++) { Main.App r=app(d(3,days[i])); Booking b=p1(r); r.bookings().pay(b.id()); r.history().execute(new CancelBookingCommand(r.bookings(),b.id())); check("R"+(i+1),amounts[i],b.refund().toString()); }
        Main.App gold=app(d(6,30)); Booking g=p3(gold); gold.bookings().pay(g.id()); gold.history().execute(new CancelBookingCommand(gold.bookings(),g.id())); check("R4","1702.56",g.refund().toString());
        Main.App unpaid=app(d(3,1)); Booking u=p1(unpaid); unpaid.history().execute(new CancelBookingCommand(unpaid.bookings(),u.id())); check("R5","CANCELLED 0.00",u.status()+" "+u.refund());
        Main.App l=app(d(3,10)); Booking b=book(l,201,d(3,10),3,Membership.REGULAR,false,false,false,"0591234567");
        String rejected0 = "NOT REJECTED";
        try { book(l,201,d(3,12),2,Membership.REGULAR,false,false,false,""); } catch (hotelhub.error.RoomNotAvailableException e) { rejected0 = "REJECTED"; System.out.println("Expected error: " + e.getMessage()); }
        check("L1", "REJECTED", rejected0);
        Booking next=book(l,201,d(3,13),2,Membership.REGULAR,false,false,false,""); check("L2",BookingStatus.PENDING,next.status());
        String rejected1 = "NOT REJECTED";
        try { book(l,302,d(3,10),3,Membership.REGULAR,false,false,false,""); } catch (hotelhub.error.RoomNotAvailableException e) { rejected1 = "REJECTED"; System.out.println("Expected error: " + e.getMessage()); }
        check("L3", "REJECTED", rejected1);
        String rejected2 = "NOT REJECTED";
        try { l.history().execute(new CheckInCommand(l.bookings(),b.id())); } catch (hotelhub.error.InvalidStateTransitionException e) { rejected2 = "REJECTED"; System.out.println("Expected error: " + e.getMessage()); }
        check("L4", "REJECTED", rejected2);
        l.bookings().pay(b.id()); l.history().execute(new CheckInCommand(l.bookings(),b.id())); l.clock().setDate(d(3,13)); l.history().execute(new CheckOutCommand(l.bookings(),b.id()));
        check("L5","CHECKED_OUT DIRTY true true true",b.status()+" "+b.room().status()+" "+(l.housekeeping().tasks().size()==1)+" "+(countMessages(l.email().messages(), b.id())==4)+" "+(countMessages(l.audit().entries(), b.id())==4));
        l.history().undo(); check("U1","CHECKED_IN OCCUPIED 0",b.status()+" "+b.room().status()+" "+l.housekeeping().tasks().size());
        l.history().redo(); check("U2","CHECKED_OUT DIRTY 1",b.status()+" "+b.room().status()+" "+l.housekeeping().tasks().size());
        l.housekeeping().clean(b.id()); check("L6","AVAILABLE true",b.room().status()+" "+l.housekeeping().tasks().get(0).completed());
        int smsBefore=l.sms().messages().size(),emailBefore=l.email().messages().size(); l.bookings().pay(next.id()); check("L7","1 0",(l.email().messages().size()-emailBefore)+" "+(l.sms().messages().size()-smsBefore));
        String rejected3 = "NOT REJECTED";
        try { new Email("ahmad.mail.com"); } catch (HotelException e) { rejected3 = "REJECTED"; System.out.println("Expected error: " + e.getMessage()); }
        check("L8", "REJECTED", rejected3);
        Main.App r=app(d(3,1)); Booking rb=p1(r); r.bookings().pay(rb.id()); r.history().execute(new CancelBookingCommand(r.bookings(),rb.id())); String rejected4 = "NOT REJECTED";
        try { r.history().undo(); } catch (HotelException e) { rejected4 = "REJECTED"; System.out.println("Expected error: " + e.getMessage()); }
        check("U3", "REJECTED", rejected4);
        // Additional business rules beyond Appendix A.
        Main.App x = app(d(3,1)); Booking q = p1(x); x.bookings().pay(q.id());
        String early = "NOT REJECTED";
        try { x.bookings().noShow(q.id()); } catch (hotelhub.error.InvalidStateTransitionException e) { early = "REJECTED"; System.out.println("Expected error: " + e.getMessage()); }
        check("Extra: no-show before arrival", "REJECTED", early);
        Main.App n=app(d(3,10)); Booking nb=p1(n);n.bookings().pay(nb.id());n.bookings().noShow(nb.id());check("Extra: no-show",BookingStatus.NO_SHOW,nb.status());
        Main.App m=app(d(3,10));Booking mb=p1(m);m.bookings().pay(mb.id());m.history().execute(new CheckInCommand(m.bookings(),mb.id()));m.clock().setDate(d(3,13));m.history().execute(new CheckOutCommand(m.bookings(),mb.id()));Booking dirty=book(m,101,d(3,13),2,Membership.REGULAR,false,false,false,"");m.bookings().pay(dirty.id());String rejected5 = "NOT REJECTED";
        try { m.bookings().checkIn(dirty.id()); } catch (hotelhub.error.RoomNotAvailableException e) { rejected5 = "REJECTED"; System.out.println("Expected error: " + e.getMessage()); }
        check("Extra: dirty room", "REJECTED", rejected5);m.housekeeping().clean(mb.id());m.bookings().checkIn(dirty.id());check("Extra: cleaned check-in",BookingStatus.CHECKED_IN,dirty.status());
        // Report regressions: paid amounts less their associated refunds.
        String[] netRevenue = {"0.00", "87.00", "174.00"};
        for (int i = 0; i < days.length; i++) {
            Main.App fixture = app(d(3, days[i]));
            Booking reservation = p1(fixture);
            fixture.bookings().pay(reservation.id());
            fixture.history().execute(new CancelBookingCommand(fixture.bookings(), reservation.id()));
            check("Report: cancellation " + (i + 1), netRevenue[i], revenue(fixture, YearMonth.of(2027, 3)));
        }
        check("Report: no-show retained payment", "174.00", revenue(n, YearMonth.of(2027, 3)));
        check("Report: unpaid cancellation", "0.00", revenue(unpaid, YearMonth.of(2027, 3)));
        Main.App crossMonth = app(d(2, 20));
        Booking march = p1(crossMonth);
        crossMonth.bookings().pay(march.id());
        check("Report: confirmed booking", "174.00", revenue(crossMonth, YearMonth.of(2027, 3)));
        crossMonth.history().execute(new CancelBookingCommand(crossMonth.bookings(), march.id()));
        check("Report: cross-month refund (arrival month)", "0.00", revenue(crossMonth, YearMonth.of(2027, 3)));
        check("Report: cross-month refund (refund month)", "0.00", revenue(crossMonth, YearMonth.of(2027, 2)));
        Main.App occupancy = app(d(3, 30));
        book(occupancy, 101, d(3, 30), 4, Membership.REGULAR, false, false, false, "");
        String marchReport = occupancy.reports().report(YearMonth.of(2027, 3));
        String aprilReport = occupancy.reports().report(YearMonth.of(2027, 4));
        check("Report: March overlap", true, marchReport.contains("Booked room-nights: 2 / "));
        check("Report: April overlap", true, aprilReport.contains("Booked room-nights: 2 / "));
        java.nio.file.Path reportFile = java.nio.file.Files.createTempFile("hotelhub-report-", ".txt");
        try {
            occupancy.reports().export(YearMonth.of(2027, 3), reportFile);
            check("Report: exported text", marchReport, java.nio.file.Files.readString(reportFile).stripTrailing());
        } finally {
            java.nio.file.Files.deleteIfExists(reportFile);
        }
        System.out.println("RESULT: "+passed+" passed, "+failed+" failed"); if(failed>0) throw new HotelException("Acceptance checks failed");
    }
}
