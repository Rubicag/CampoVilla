package com.campovilla.service;

import com.campovilla.exception.BusinessException;
import com.campovilla.exception.ResourceNotFoundException;
import com.campovilla.model.Cancha;
import com.campovilla.model.Reserva;
import com.campovilla.model.Usuario;
import com.campovilla.repository.ReservaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.sql.Date;
import java.sql.Time;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;

    @InjectMocks
    private ReservaService reservaService;

    private Reserva reserva;
    private Usuario usuario;
    private Cancha cancha;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1);
        usuario.setNombre("Juan Pérez");
        usuario.setCorreo("juan@example.com");

        cancha = new Cancha();
        cancha.setId(1);
        cancha.setNombre("Cancha 1");
        cancha.setPrecioHora(java.math.BigDecimal.valueOf(50.0));

        reserva = new Reserva();
        reserva.setId(1);
        reserva.setUsuario(usuario);
        reserva.setCancha(cancha);
        reserva.setEstado("Pendiente");
        reserva.setFechaReserva(Date.valueOf("2025-12-01"));
        reserva.setHoraInicio(Time.valueOf("10:00:00"));
        reserva.setHoraFin(Time.valueOf("11:00:00"));
    }

    @Test
    void testFindAllPaginated() {
        List<Reserva> reservas = Arrays.asList(reserva);
        Page<Reserva> page = new PageImpl<>(reservas);
        Pageable pageable = PageRequest.of(0, 10);

        when(reservaRepository.findAll(pageable)).thenReturn(page);

        Page<Reserva> result = reservaService.findAllPaginated(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(reserva.getId(), result.getContent().get(0).getId());
        verify(reservaRepository, times(1)).findAll(pageable);
    }

    @Test
    void testFindByIdOrThrow_Success() {
        when(reservaRepository.findById(1)).thenReturn(Optional.of(reserva));

        Reserva result = reservaService.findByIdOrThrow(1);

        assertNotNull(result);
        assertEquals(reserva.getId(), result.getId());
        verify(reservaRepository, times(1)).findById(1);
    }

    @Test
    void testFindByIdOrThrow_NotFound() {
        when(reservaRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            reservaService.findByIdOrThrow(999);
        });

        verify(reservaRepository, times(1)).findById(999);
    }

    @Test
    void testCrearReserva_Success() {
        when(reservaRepository.findReservasConflictivas(any(), any(), any(), any()))
                .thenReturn(Arrays.asList());
        when(reservaRepository.save(any(Reserva.class))).thenReturn(reserva);

        Reserva result = reservaService.crearReserva(reserva);

        assertNotNull(result);
        assertEquals(reserva.getId(), result.getId());
        verify(reservaRepository, times(1)).save(any(Reserva.class));
    }

    @Test
    void testCrearReserva_ConflictoDepartamento() {
        when(reservaRepository.findReservasConflictivas(any(), any(), any(), any()))
                .thenReturn(Arrays.asList(reserva));

        assertThrows(BusinessException.class, () -> {
            reservaService.crearReserva(reserva);
        });

        verify(reservaRepository, never()).save(any(Reserva.class));
    }

    @Test
    void testCancelarReserva_Success() {
        when(reservaRepository.findById(1)).thenReturn(Optional.of(reserva));
        when(reservaRepository.save(any(Reserva.class))).thenReturn(reserva);

        Reserva result = reservaService.cancelarReserva(1, "Cliente canceló");

        assertNotNull(result);
        assertEquals("Cancelada", result.getEstado());
        verify(reservaRepository, times(1)).save(any(Reserva.class));
    }

    @Test
    void testCancelarReserva_YaCancelada() {
        reserva.setEstado("Cancelada");
        when(reservaRepository.findById(1)).thenReturn(Optional.of(reserva));

        assertThrows(BusinessException.class, () -> {
            reservaService.cancelarReserva(1, "Motivo");
        });

        verify(reservaRepository, never()).save(any(Reserva.class));
    }

    @Test
    void testDeleteById_Success() {
        when(reservaRepository.existsById(1)).thenReturn(true);
        doNothing().when(reservaRepository).deleteById(1);

        assertDoesNotThrow(() -> {
            reservaService.deleteById(1);
        });

        verify(reservaRepository, times(1)).deleteById(1);
    }

    @Test
    void testDeleteById_NotFound() {
        when(reservaRepository.existsById(999)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> {
            reservaService.deleteById(999);
        });

        verify(reservaRepository, never()).deleteById(any());
    }

    @Test
    void testSave_EstadoPorDefecto() {
        Reserva nuevaReserva = new Reserva();
        nuevaReserva.setUsuario(usuario);
        nuevaReserva.setCancha(cancha);
        nuevaReserva.setEstado(null);

        when(reservaRepository.save(any(Reserva.class))).thenAnswer(invocation -> {
            Reserva r = invocation.getArgument(0);
            r.setId(1);
            return r;
        });

        Reserva result = reservaService.save(nuevaReserva);

        assertNotNull(result);
        assertEquals("Pendiente", result.getEstado());
        verify(reservaRepository, times(1)).save(any(Reserva.class));
    }
}
