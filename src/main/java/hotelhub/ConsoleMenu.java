package hotelhub;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Booking;
import hotelhub.model.DateRange;
import hotelhub.model.Email;
import hotelhub.model.Guest;
import hotelhub.model.Membership;
import hotelhub.model.Room;
import hotelhub.pricing.PricingPolicy;
import hotelhub.payment.PaymentGateway;
import hotelhub.command.CancelBookingCommand;
import hotelhub.command.CheckInCommand;
import hotelhub.command.CheckOutCommand;
import hotelhub.command.CreateBookingCommand;
import hotelhub.error.HotelException;
import java.nio.file.Path;
public final class ConsoleMenu {
    private final Main.App app; private final Scanner input;
    public ConsoleMenu(Main.App app,Scanner input) { this.app=app;this.input=input; }
    private String ask(String prompt) { System.out.print(prompt+": "); return input.nextLine().trim(); }
    private int number(String prompt) { return Integer.parseInt(ask(prompt)); }
    private boolean yes(String prompt) { return ask(prompt+" (y/n)").equalsIgnoreCase("y"); }
    private int id() { return number("Booking ID"); }
    private void create() {
        Guest guest=new Guest(ask("Guest name"),new Email(ask("Email")),ask("Phone (blank optional)"),Membership.valueOf(ask("Membership REGULAR/SILVER/GOLD").toUpperCase(Locale.ROOT)));
        for (Room roomItem : app.bookings().rooms()) { System.out.println(roomItem); } int room=number("Room number");
        DateRange dates=new DateRange(LocalDate.parse(ask("Check-in YYYY-MM-DD")),LocalDate.parse(ask("Check-out YYYY-MM-DD")));
        CreateBookingCommand command=new CreateBookingCommand(app.bookings(),guest,room,dates,yes("Extra bed"),yes("Airport pickup"),yes("Late checkout"),ask("Special requests"));
        app.history().execute(command); System.out.println(command.booking());
    }
    public void run() {
        while(input.hasNextLine()) {
            System.out.println("\nHotelHub | Date: "+app.clock().instant().atZone(app.clock().getZone()).toLocalDate()+"\n1 Receptionist | 2 Housekeeping | 3 Manager | 4 Run acceptance scenarios | 0 Exit");
            try { switch(ask("Role")) {
case "1": receptionist();
 break;
case "2": housekeeping();
 break;
case "3": manager();
 break;
case "4": AcceptanceScenarios.run();
 break;
case "0": { return; }
default: System.out.println("Unknown option"); } }
            catch(Exception e) { System.out.println("ERROR: "+e.getMessage()); }
        }
    }
    private void receptionist() {
        while(true) { System.out.println("\n1 Create booking | 2 Pay | 3 Check in | 4 Check out | 5 Cancel | 6 No-show | 7 Undo | 8 Redo | 9 List bookings | 10 List rooms | 0 Back");
            try { switch(ask("Action")) {
case "1": create();
 break;
case "2": { app.bookings().pay(id()); app.history().clearRedo(); }
 break;
case "3": app.history().execute(new CheckInCommand(app.bookings(),id()));
 break;
case "4": app.history().execute(new CheckOutCommand(app.bookings(),id()));
 break;
case "5": app.history().execute(new CancelBookingCommand(app.bookings(),id()));
 break;
case "6": { app.bookings().noShow(id()); app.history().clearRedo(); }
 break;
case "7": app.history().undo();
 break;
case "8": app.history().redo();
 break;
case "9": for (Booking item : app.bookings().all()) { System.out.println(item); }
 break;
case "10": for (Room roomItem : app.bookings().rooms()) { System.out.println(roomItem); }
 break;
case "0": { return; }
default: System.out.println("Unknown option");
            } } catch(NoSuchElementException e) { return; } catch(Exception e) { System.out.println("ERROR: "+e.getMessage()); }
        }
    }
    private void housekeeping() {
        while(true) { System.out.println("\n1 List tasks | 2 Mark cleaned | 0 Back");
            try { switch(ask("Action")) {
case "1": for (hotelhub.model.HousekeepingTask task : app.housekeeping().tasks()) { System.out.println(task); }
 break;
case "2": { app.housekeeping().clean(id()); app.history().clearRedo(); }
 break;
case "0": { return; }
default: System.out.println("Unknown option"); } }
            catch(NoSuchElementException e) { return; } catch(Exception e) { System.out.println("ERROR: "+e.getMessage()); }
        }
    }
    private void manager() {
        while(true) { System.out.println("\n1 Pricing policy | 2 Payment provider | 3 Monthly report and export | 4 Audit log | 5 Set demo date | 0 Back");
            try { switch(ask("Action")) {
case "1": { PricingPolicy p=app.policies().get(ask("STANDARD/RAMADAN").toUpperCase(Locale.ROOT)); if(p==null) throw new HotelException("Unknown pricing policy"); app.pricing().setPolicy(p); }
 break;
case "2": { PaymentGateway p=app.gateways().get(ask("PAYFAST/GLOBALPAY").toUpperCase(Locale.ROOT)); if(p==null) throw new HotelException("Unknown payment provider"); app.payments().setGateway(p); }
 break;
case "3": { YearMonth month=YearMonth.parse(ask("Month YYYY-MM")); Path path=Path.of("report-"+month+".txt"); app.reports().export(month,path); System.out.println("Saved "+path); }
 break;
case "4": for (String entry : app.audit().entries()) { System.out.println(entry); }
 break;
case "5": app.clock().setDate(LocalDate.parse(ask("Demo date YYYY-MM-DD")));
 break;
case "0": { return; }
default: System.out.println("Unknown option");
            } } catch(NoSuchElementException e) { return; } catch(Exception e) { System.out.println("ERROR: "+e.getMessage()); }
        }
    }
}
