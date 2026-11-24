package ch.tbz.m450;

import ch.tbz.m450.controller.AddressController;
import ch.tbz.m450.repository.Address;
import ch.tbz.m450.service.AddressService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Startet die ganze Applikation mit H2 und testet Service und Datenbank zusammen.
 */
@SpringBootTest
class AddressbookApplicationTests {

    @Autowired
    private AddressController addressController;

    @Autowired
    private AddressService addressService;

    @Test
    @DisplayName("Spring Context startet")
    void contextLoads() {
        assertNotNull(addressController);
        assertNotNull(addressService);
    }

    @Test
    @DisplayName("Service mit echter Datenbank: speichern und sortiert lesen")
    void serviceWithDatabase() {
        addressService.save(new Address(10, "Carla", "Zimmermann", null, null));
        addressService.save(new Address(11, "Beat", "Beispiel", null, null));

        List<String> lastnames = addressService.getAll().stream().map(Address::getLastname).toList();

        assertEquals(List.of("Beispiel", "Zimmermann"), lastnames);
    }
}
