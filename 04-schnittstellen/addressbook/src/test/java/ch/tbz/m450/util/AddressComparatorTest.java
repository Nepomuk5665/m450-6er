package ch.tbz.m450.util;

import ch.tbz.m450.repository.Address;
import ch.tbz.m450.util.AddressComparator.Attribute;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AddressComparatorTest {

    private Address muster;
    private Address beispiel;

    @BeforeEach
    void setUp() {
        muster = new Address(1, "Anna", "Muster", "044 111 11 11", new Date(1000));
        beispiel = new Address(2, "Beat", "Beispiel", "044 222 22 22", new Date(2000));
    }

    @Nested
    @DisplayName("Aufgabe 1: Standard (Nachname, dann Vorname)")
    class Standard {

        private final AddressComparator comparator = new AddressComparator();

        @Test
        @DisplayName("Vergleicht zuerst den Nachnamen")
        void lastname() {
            assertTrue(comparator.compare(beispiel, muster) < 0);
            assertTrue(comparator.compare(muster, beispiel) > 0);
        }

        @Test
        @DisplayName("Gleicher Nachname: Vorname entscheidet")
        void sameLastnameUsesFirstname() {
            Address anna = new Address(1, "Anna", "Muster", null, null);
            Address zoe = new Address(2, "Zoe", "Muster", null, null);
            assertTrue(comparator.compare(anna, zoe) < 0);
            assertTrue(comparator.compare(zoe, anna) > 0);
        }

        @Test
        @DisplayName("Gleicher Name gibt 0, andere Felder zählen nicht")
        void sameName() {
            Address other = new Address(99, "Anna", "Muster", "079 999 99 99", new Date(5000));
            assertEquals(0, comparator.compare(muster, other));
        }

        @Test
        @DisplayName("Gleiche Adresse mit sich selbst gibt 0")
        void sameObject() {
            assertEquals(0, comparator.compare(muster, muster));
        }

        @Test
        @DisplayName("Gross-/Kleinschreibung spielt keine Rolle")
        void ignoresCase() {
            Address lower = new Address(3, "anna", "muster", null, null);
            assertEquals(0, comparator.compare(muster, lower));
        }

        @Test
        @DisplayName("Fehlender Nachname kommt ans Ende")
        void nullLastnameLast() {
            Address noName = new Address(3, "Anna", null, null, null);
            Address noName2 = new Address(4, "Anna", null, null, null);
            assertTrue(comparator.compare(noName, muster) > 0);
            assertTrue(comparator.compare(muster, noName) < 0);
            assertEquals(0, comparator.compare(noName, noName2));
        }

        @Test
        @DisplayName("Ist symmetrisch (sgn(a,b) == -sgn(b,a))")
        void symmetric() {
            assertEquals(Integer.signum(comparator.compare(muster, beispiel)),
                    -Integer.signum(comparator.compare(beispiel, muster)));
        }

        @Test
        @DisplayName("Sortiert eine Liste richtig")
        void sortList() {
            Address zimmermann = new Address(3, "Carla", "Zimmermann", null, null);
            Address annaMeier = new Address(4, "Anna", "Meier", null, null);
            Address beatMeier = new Address(5, "Beat", "Meier", null, null);
            List<Address> list = new ArrayList<>(List.of(zimmermann, muster, beatMeier, beispiel, annaMeier));

            list.sort(comparator);

            assertEquals(List.of(beispiel, annaMeier, beatMeier, muster, zimmermann), list);
        }
    }

    @Nested
    @DisplayName("Aufgabe 2: zusätzliche Attribute")
    class Attributes {

        @Test
        @DisplayName("Nach Telefonnummer")
        void phonenumber() {
            AddressComparator comparator = new AddressComparator(Attribute.PHONENUMBER);
            assertTrue(comparator.compare(muster, beispiel) < 0);
        }

        @Test
        @DisplayName("Nach Registrierungsdatum (älteste zuerst)")
        void registrationDate() {
            AddressComparator comparator = new AddressComparator(Attribute.REGISTRATION_DATE);
            assertTrue(comparator.compare(muster, beispiel) < 0);
            assertTrue(comparator.compare(beispiel, muster) > 0);
        }

        @Test
        @DisplayName("Nach ID")
        void id() {
            AddressComparator comparator = new AddressComparator(Attribute.ID);
            assertTrue(comparator.compare(muster, beispiel) < 0);
            assertEquals(0, comparator.compare(muster, new Address(1, "X", "Y", null, null)));
        }

        @Test
        @DisplayName("Nach Vorname statt Nachname")
        void firstnameFirst() {
            Address anna = new Address(1, "Anna", "Zimmermann", null, null);
            Address beat = new Address(2, "Beat", "Abegg", null, null);
            assertTrue(new AddressComparator(Attribute.FIRSTNAME).compare(anna, beat) < 0);
            assertTrue(new AddressComparator().compare(anna, beat) > 0);
        }

        @Test
        @DisplayName("Gleicher Name, dann nach Datum")
        void nameThenDate() {
            AddressComparator comparator = new AddressComparator(
                    Attribute.LASTNAME, Attribute.FIRSTNAME, Attribute.REGISTRATION_DATE);
            Address older = new Address(1, "Anna", "Muster", null, new Date(1000));
            Address newer = new Address(2, "Anna", "Muster", null, new Date(9000));
            assertTrue(comparator.compare(older, newer) < 0);
            assertTrue(comparator.compare(newer, older) > 0);
        }

        @Test
        @DisplayName("Fehlendes Datum kommt ans Ende")
        void nullDateLast() {
            AddressComparator comparator = new AddressComparator(Attribute.REGISTRATION_DATE);
            Address noDate = new Address(3, "Anna", "Muster", null, null);
            assertTrue(comparator.compare(noDate, muster) > 0);
        }

        @ParameterizedTest(name = "{0}: gleiche Werte geben 0")
        @EnumSource(Attribute.class)
        void equalValues(Attribute attribute) {
            Address copy = new Address(muster.getId(), muster.getFirstname(), muster.getLastname(),
                    muster.getPhonenumber(), muster.getRegistrationDate());
            assertEquals(0, new AddressComparator(attribute).compare(muster, copy));
        }

        @Test
        @DisplayName("Ohne Attribut gibt es eine Exception")
        void noAttribute() {
            assertThrows(IllegalArgumentException.class, () -> new AddressComparator(new Attribute[0]));
        }
    }
}
