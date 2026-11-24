package ch.tbz.m450.util;

import ch.tbz.m450.repository.Address;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Vergleicht Adressen nach einer Liste von Attributen. Ist das erste Attribut gleich,
 * wird das naechste verglichen usw.
 * Ohne Angabe wird nach Nachname und dann nach Vorname sortiert.
 * Texte werden ohne Gross-/Kleinschreibung verglichen, leere Werte (null) kommen ans Ende.
 */
public class AddressComparator implements Comparator<Address> {

    public enum Attribute {
        LASTNAME(Address::getLastname),
        FIRSTNAME(Address::getFirstname),
        PHONENUMBER(Address::getPhonenumber),
        REGISTRATION_DATE(Address::getRegistrationDate),
        ID(Address::getId);

        private final Function<Address, ? extends Comparable<?>> getter;

        Attribute(Function<Address, ? extends Comparable<?>> getter) {
            this.getter = getter;
        }
    }

    private final List<Attribute> attributes;

    public AddressComparator() {
        this(Attribute.LASTNAME, Attribute.FIRSTNAME);
    }

    public AddressComparator(Attribute... attributes) {
        if (attributes.length == 0) {
            throw new IllegalArgumentException("Mindestens ein Attribut angeben");
        }
        this.attributes = List.of(attributes);
    }

    @Override
    public int compare(Address a1, Address a2) {
        for (Attribute attribute : attributes) {
            int result = compareValues(attribute.getter.apply(a1), attribute.getter.apply(a2));
            if (result != 0) {
                return result;
            }
        }
        return 0;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static int compareValues(Comparable v1, Comparable v2) {
        if (v1 == null && v2 == null) {
            return 0;
        }
        if (v1 == null) {
            return 1;
        }
        if (v2 == null) {
            return -1;
        }
        if (v1 instanceof String s1 && v2 instanceof String s2) {
            return String.CASE_INSENSITIVE_ORDER.compare(s1, s2);
        }
        return v1.compareTo(v2);
    }
}
