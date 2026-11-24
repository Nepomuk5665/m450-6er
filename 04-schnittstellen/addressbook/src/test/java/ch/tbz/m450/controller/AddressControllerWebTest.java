package ch.tbz.m450.controller;

import ch.tbz.m450.repository.Address;
import ch.tbz.m450.service.AddressService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testet die REST Schnittstelle über HTTP (MockMvc). Nur der Web Teil von Spring wird gestartet,
 * der Service ist ein Mock, es braucht also keine Datenbank.
 */
@WebMvcTest(AddressController.class)
class AddressControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AddressService addressService;

    @Test
    @DisplayName("POST /address gibt 201 und die Adresse als JSON")
    void postAddress() throws Exception {
        when(addressService.save(any(Address.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/address")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"firstname\":\"Anna\",\"lastname\":\"Muster\",\"phonenumber\":\"044 111 11 11\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstname").value("Anna"))
                .andExpect(jsonPath("$.lastname").value("Muster"));

        verify(addressService).save(any(Address.class));
    }

    @Test
    @DisplayName("GET /address gibt alle Adressen als JSON Array")
    void getAll() throws Exception {
        when(addressService.getAll()).thenReturn(List.of(
                new Address(2, "Beat", "Beispiel", null, null),
                new Address(1, "Anna", "Muster", null, null)));

        mockMvc.perform(get("/address"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].lastname").value("Beispiel"))
                .andExpect(jsonPath("$[1].lastname").value("Muster"));
    }

    @Test
    @DisplayName("GET /address/{id} gibt die Adresse")
    void getOne() throws Exception {
        when(addressService.getAddress(1)).thenReturn(Optional.of(new Address(1, "Anna", "Muster", null, null)));

        mockMvc.perform(get("/address/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstname").value("Anna"));
    }

    @Test
    @DisplayName("GET /address/{id} mit unbekannter ID gibt 404")
    void getOneNotFound() throws Exception {
        when(addressService.getAddress(42)).thenReturn(Optional.empty());

        mockMvc.perform(get("/address/42"))
                .andExpect(status().isNotFound());
    }
}
