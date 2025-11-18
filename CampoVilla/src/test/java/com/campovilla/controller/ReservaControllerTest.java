package com.campovilla.controller;

import com.campovilla.model.Reserva;
import com.campovilla.service.ReservaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class ReservaControllerTest {
    private MockMvc mockMvc;

    @Mock
    private ReservaService reservaService;

    @InjectMocks
    private ReservaController reservaController;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(reservaController).build();
    }

    @Test
    public void testGetAll() throws Exception {
        Reserva reserva = new Reserva();
        when(reservaService.findAll()).thenReturn(Arrays.asList(reserva));
        mockMvc.perform(get("/reserva/api"))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetByIdFound() throws Exception {
        Reserva reserva = new Reserva();
        when(reservaService.findById(1)).thenReturn(Optional.of(reserva));
        mockMvc.perform(get("/reserva/api/1"))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetByIdNotFound() throws Exception {
        when(reservaService.findById(1)).thenReturn(Optional.empty());
        mockMvc.perform(get("/reserva/api/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testCreate() throws Exception {
        Reserva reserva = new Reserva();
        when(reservaService.save(any(Reserva.class))).thenReturn(reserva);
        mockMvc.perform(post("/reserva/api")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isOk());
    }

    @Test
    public void testUpdateNotFound() throws Exception {
        when(reservaService.findById(1)).thenReturn(Optional.empty());
        mockMvc.perform(put("/reserva/api/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteNotFound() throws Exception {
        when(reservaService.findById(1)).thenReturn(Optional.empty());
        mockMvc.perform(delete("/reserva/api/1"))
                .andExpect(status().isNotFound());
    }
}
