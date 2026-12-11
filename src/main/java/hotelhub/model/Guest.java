package hotelhub.model;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.error.HotelException;
public final class Guest {
    private final String name;
    private final Email email;
    private final String phone;
    private final Membership membership;
    public Guest(String name, Email email, String phone, Membership membership) {
        if (name == null || name.isBlank() || email == null || membership == null) throw new HotelException("Guest name, email and membership are required"); phone = phone == null ? "" : phone.trim();
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.membership = membership;
    }
    public String name() { return name; }
    public Email email() { return email; }
    public String phone() { return phone; }
    public Membership membership() { return membership; }

    
    public boolean hasPhone() { return !phone.isBlank(); }
}
