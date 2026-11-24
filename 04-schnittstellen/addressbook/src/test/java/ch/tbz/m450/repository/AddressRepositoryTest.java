package ch.tbz.m450.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integrationstest mit der echten H2 In-Memory Datenbank (kein Mock).
 */
@DataJpaTest
class AddressRepositoryTest {

    @Autowired
    private AddressRepository addressRepository;

    @BeforeEach
    void setUp() {
        addressRepository.deleteAll();
    }

    @Test
    @DisplayName("Gespeicherte Adresse kann wieder gelesen werden")
    void saveAndFind() {
        Date date = new Date();
        addressRepository.save(new Address(1, "Anna", "Muster", "044 111 11 11", date));

        Optional<Address> found = addressRepository.findById(1);

        assertTrue(found.isPresent());
        assertEquals("Anna", found.get().getFirstname());
        assertEquals("Muster", found.get().getLastname());
        assertEquals("044 111 11 11", found.get().getPhonenumber());
    }

    @Test
    @DisplayName("findAll gibt alle gespeicherten Adressen")
    void findAll() {
        addressRepository.save(new Address(1, "Anna", "Muster", null, null));
        addressRepository.save(new Address(2, "Beat", "Beispiel", null, null));

        assertEquals(2, addressRepository.findAll().size());
    }

    @Test
    @DisplayName("Unbekannte ID gibt leeres Optional")
    void notFound() {
        assertTrue(addressRepository.findById(99).isEmpty());
    }

    @Test
    @DisplayName("Speichern mit gleicher ID überschreibt die Adresse")
    void saveSameIdUpdates() {
        addressRepository.save(new Address(1, "Anna", "Muster", null, null));
        addressRepository.save(new Address(1, "Anna", "Neuer Name", null, null));

        assertEquals(1, addressRepository.count());
        assertEquals("Neuer Name", addressRepository.findById(1).orElseThrow().getLastname());
    }
}
