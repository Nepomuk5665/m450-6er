package ch.tbz.m450.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class AddressTest {

    private Date date;
    private Address address;

    @BeforeEach
    void setUp() {
        date = new Date(1700000000000L);
        address = new Address(1, "Anna", "Muster", "044 123 45 67", date);
    }

    @Test
    @DisplayName("Konstruktor mit allen Feldern setzt alle Werte")
    void allArgsConstructor() {
        assertAll(
                () -> assertEquals(1, address.getId()),
                () -> assertEquals("Anna", address.getFirstname()),
                () -> assertEquals("Muster", address.getLastname()),
                () -> assertEquals("044 123 45 67", address.getPhonenumber()),
                () -> assertEquals(date, address.getRegistrationDate()));
    }

    @Test
    @DisplayName("Leerer Konstruktor: alles leer bzw. 0")
    void noArgsConstructor() {
        Address empty = new Address();
        assertAll(
                () -> assertEquals(0, empty.getId()),
                () -> assertNull(empty.getFirstname()),
                () -> assertNull(empty.getLastname()),
                () -> assertNull(empty.getPhonenumber()),
                () -> assertNull(empty.getRegistrationDate()));
    }

    @Test
    @DisplayName("Setter ändern die Werte")
    void setters() {
        Date newDate = new Date(0);
        address.setId(2);
        address.setFirstname("Beat");
        address.setLastname("Beispiel");
        address.setPhonenumber("079 000 00 00");
        address.setRegistrationDate(newDate);

        assertAll(
                () -> assertEquals(2, address.getId()),
                () -> assertEquals("Beat", address.getFirstname()),
                () -> assertEquals("Beispiel", address.getLastname()),
                () -> assertEquals("079 000 00 00", address.getPhonenumber()),
                () -> assertEquals(newDate, address.getRegistrationDate()));
    }
}
