package ch.tbz.m450.service;

import ch.tbz.m450.repository.Address;
import ch.tbz.m450.repository.AddressRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Testet den Service ohne Datenbank: das Repository ist ein Mockito Mock.
 */
@ExtendWith(MockitoExtension.class)
class AddressServiceTest {

    @Mock
    private AddressRepository addressRepository;

    @InjectMocks
    private AddressService addressService;

    private Address muster;
    private Address beispiel;
    private Address zimmermann;

    @BeforeEach
    void setUp() {
        muster = new Address(1, "Anna", "Muster", "044 111 11 11", new Date());
        beispiel = new Address(2, "Beat", "Beispiel", "044 222 22 22", new Date());
        zimmermann = new Address(3, "Carla", "Zimmermann", "044 333 33 33", new Date());
    }

    @Test
    @DisplayName("save gibt die Adresse ans Repository weiter")
    void save() {
        when(addressRepository.save(muster)).thenReturn(muster);

        Address saved = addressService.save(muster);

        assertSame(muster, saved);
        verify(addressRepository, times(1)).save(muster);
        verifyNoMoreInteractions(addressRepository);
    }

    @Test
    @DisplayName("getAll gibt die Adressen sortiert nach Name zurück")
    void getAllSorted() {
        when(addressRepository.findAll()).thenReturn(List.of(zimmermann, muster, beispiel));

        List<Address> all = addressService.getAll();

        assertEquals(List.of(beispiel, muster, zimmermann), all);
        verify(addressRepository).findAll();
    }

    @Test
    @DisplayName("getAll mit leerer Datenbank gibt leere Liste")
    void getAllEmpty() {
        when(addressRepository.findAll()).thenReturn(List.of());

        assertTrue(addressService.getAll().isEmpty());
    }

    @Test
    @DisplayName("getAddress findet eine vorhandene Adresse")
    void getAddressFound() {
        when(addressRepository.findById(1)).thenReturn(Optional.of(muster));

        Optional<Address> result = addressService.getAddress(1);

        assertTrue(result.isPresent());
        assertSame(muster, result.get());
        verify(addressRepository).findById(1);
    }

    @Test
    @DisplayName("getAddress mit unbekannter ID gibt leeres Optional")
    void getAddressNotFound() {
        when(addressRepository.findById(42)).thenReturn(Optional.empty());

        assertTrue(addressService.getAddress(42).isEmpty());
        verify(addressRepository).findById(42);
        verify(addressRepository, never()).findAll();
    }
}
