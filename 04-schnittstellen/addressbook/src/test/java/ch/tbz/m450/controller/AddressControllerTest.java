package ch.tbz.m450.controller;

import ch.tbz.m450.repository.Address;
import ch.tbz.m450.service.AddressService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit Test vom Controller: der Service ist gemockt, es läuft kein Spring.
 */
@ExtendWith(MockitoExtension.class)
class AddressControllerTest {

    @Mock
    private AddressService addressService;

    @InjectMocks
    private AddressController addressController;

    private Address muster;

    @BeforeEach
    void setUp() {
        muster = new Address(1, "Anna", "Muster", "044 111 11 11", new Date());
    }

    @Test
    @DisplayName("createAddress gibt 201 und die gespeicherte Adresse")
    void createAddress() {
        when(addressService.save(muster)).thenReturn(muster);

        ResponseEntity<Address> response = addressController.createAddress(muster);

        assertEquals(201, response.getStatusCode().value());
        assertSame(muster, response.getBody());
        verify(addressService).save(muster);
    }

    @Test
    @DisplayName("getAddresses gibt 200 und die Liste vom Service")
    void getAddresses() {
        List<Address> list = List.of(muster);
        when(addressService.getAll()).thenReturn(list);

        ResponseEntity<List<Address>> response = addressController.getAddresses();

        assertEquals(200, response.getStatusCode().value());
        assertEquals(list, response.getBody());
    }

    @Test
    @DisplayName("getAddress mit vorhandener ID gibt 200")
    void getAddressFound() {
        when(addressService.getAddress(1)).thenReturn(Optional.of(muster));

        ResponseEntity<Address> response = addressController.getAddress(1);

        assertEquals(200, response.getStatusCode().value());
        assertSame(muster, response.getBody());
    }

    @Test
    @DisplayName("getAddress mit unbekannter ID gibt 404 ohne Body")
    void getAddressNotFound() {
        when(addressService.getAddress(42)).thenReturn(Optional.empty());

        ResponseEntity<Address> response = addressController.getAddress(42);

        assertEquals(404, response.getStatusCode().value());
        assertNull(response.getBody());
    }
}
