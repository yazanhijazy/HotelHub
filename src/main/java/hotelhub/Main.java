package hotelhub;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.model.Membership;
import hotelhub.pricing.GoldRefund;
import hotelhub.pricing.PricingPolicy;
import hotelhub.pricing.PricingService;
import hotelhub.pricing.RamadanPricing;
import hotelhub.pricing.RefundPolicy;
import hotelhub.pricing.StandardPricing;
import hotelhub.pricing.StandardRefund;
import hotelhub.payment.GlobalPayAdapter;
import hotelhub.payment.PayFastAdapter;
import hotelhub.payment.PaymentGateway;
import hotelhub.payment.PaymentService;
import hotelhub.notification.AuditLog;
import hotelhub.notification.EmailListener;
import hotelhub.notification.EventPublisher;
import hotelhub.notification.HousekeepingListener;
import hotelhub.notification.SmsListener;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.HousekeepingRepository;
import hotelhub.repository.InMemoryBookingRepository;
import hotelhub.repository.InMemoryHousekeepingRepository;
import hotelhub.repository.InMemoryRoomRepository;
import hotelhub.repository.RoomRepository;
import hotelhub.service.BookingService;
import hotelhub.service.HousekeepingService;
import hotelhub.service.MutableClock;
import hotelhub.service.ReportService;
import hotelhub.command.CommandHistory;
import hotelhub.factory.DoubleRoomCreator;
import hotelhub.factory.RoomLoader;
import hotelhub.factory.SingleRoomCreator;
import hotelhub.factory.SuiteRoomCreator;
import hotelhub.error.HotelException;
import java.nio.file.*;
import com.thirdparty.*;
public final class Main {
    public static final class App {
    private final BookingService bookings;
    private final HousekeepingService housekeeping;
    private final ReportService reports;
    private final PricingService pricing;
    private final PaymentService payments;
    private final Map<String,PricingPolicy> policies;
    private final Map<String,PaymentGateway> gateways;
    private final CommandHistory history;
    private final MutableClock clock;
    private final EmailListener email;
    private final SmsListener sms;
    private final AuditLog audit;
    public App(BookingService bookings,HousekeepingService housekeeping,ReportService reports,PricingService pricing,PaymentService payments,Map<String,PricingPolicy> policies,Map<String,PaymentGateway> gateways,CommandHistory history,MutableClock clock,EmailListener email,SmsListener sms,AuditLog audit) {
        
        this.bookings = bookings;
        this.housekeeping = housekeeping;
        this.reports = reports;
        this.pricing = pricing;
        this.payments = payments;
        this.policies = Collections.unmodifiableMap(new LinkedHashMap<>(policies));
        this.gateways = Collections.unmodifiableMap(new LinkedHashMap<>(gateways));
        this.history = history;
        this.clock = clock;
        this.email = email;
        this.sms = sms;
        this.audit = audit;
    }
    public BookingService bookings() { return bookings; }
    public HousekeepingService housekeeping() { return housekeeping; }
    public ReportService reports() { return reports; }
    public PricingService pricing() { return pricing; }
    public PaymentService payments() { return payments; }
    public Map<String,PricingPolicy> policies() { return policies; }
    public Map<String,PaymentGateway> gateways() { return gateways; }
    public CommandHistory history() { return history; }
    public MutableClock clock() { return clock; }
    public EmailListener email() { return email; }
    public SmsListener sms() { return sms; }
    public AuditLog audit() { return audit; }
}
    public static App createApp(LocalDate date,String provider) throws Exception {
        MutableClock clock=new MutableClock(date,ZoneId.of("Asia/Hebron"));
        RoomLoader loader=new RoomLoader(Map.of("SINGLE",new SingleRoomCreator(),"DOUBLE",new DoubleRoomCreator(),"SUITE",new SuiteRoomCreator()));
        RoomRepository rooms=new InMemoryRoomRepository(loader.load(Path.of("rooms.txt")));
        BookingRepository bookings=new InMemoryBookingRepository(); HousekeepingRepository tasks=new InMemoryHousekeepingRepository();
        EmailListener email=new EmailListener(); SmsListener sms=new SmsListener(); AuditLog audit=new AuditLog();
        EventPublisher publisher=new EventPublisher(List.of(email,sms,new HousekeepingListener(tasks),audit));
        Map<String,PricingPolicy> policies=Map.of("STANDARD",new StandardPricing(),"RAMADAN",new RamadanPricing());
        Map<String,PaymentGateway> gateways=Map.of("PAYFAST",new PayFastAdapter(new PayFastClient(),"demo-merchant"),"GLOBALPAY",new GlobalPayAdapter(new GlobalPayGateway(),"demo-token"));
        PaymentGateway gateway=gateways.get(provider.toUpperCase(Locale.ROOT)); if(gateway==null) throw new HotelException("Unknown payment configuration: "+provider);
        PricingService pricing=new PricingService(policies.get("STANDARD")); PaymentService payments=new PaymentService(gateway);
        RefundPolicy standard=new StandardRefund(); Map<Membership,RefundPolicy> refunds=Map.of(Membership.REGULAR,standard,Membership.SILVER,standard,Membership.GOLD,new GoldRefund());
        return new App(new BookingService(bookings,rooms,pricing,payments,refunds,publisher,clock),new HousekeepingService(tasks,rooms,audit),new ReportService(bookings,rooms),pricing,payments,policies,gateways,new CommandHistory(audit),clock,email,sms,audit);
    }
    public static void main(String[] args) throws Exception {
        if(args.length>0 && args[0].equals("--acceptance")) { AcceptanceScenarios.run(); return; }
        Properties config=new Properties(); if(Files.exists(Path.of("hotel.properties"))) try(java.io.BufferedReader reader=Files.newBufferedReader(Path.of("hotel.properties"))) { config.load(reader); }
        App app=createApp(LocalDate.now(Clock.system(ZoneId.of("Asia/Hebron"))),config.getProperty("payment.provider","PAYFAST"));
        new ConsoleMenu(app,new Scanner(System.in)).run();
    }
}
