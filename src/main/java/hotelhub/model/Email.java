package hotelhub.model;

import java.math.*;
import java.time.*;
import java.util.*;
import hotelhub.error.HotelException;
public final class Email {
    private final String value;
    public Email(String value) {
        if (value == null || !value.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new HotelException("Invalid email: " + value);
        this.value = value;
    }
    public String value() { return value; }
    @Override public boolean equals(Object other) {
        if (other == null || other.getClass() != getClass()) return false;
        Email valueObject = (Email) other;
        return Objects.equals(value, valueObject.value);
    }
    @Override public int hashCode() { return Objects.hash(value); }

    
    public String toString() { return value; }
}
