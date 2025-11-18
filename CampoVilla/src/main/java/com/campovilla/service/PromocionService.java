package com.campovilla.service;

import com.campovilla.dto.PromocionDTO;
import com.campovilla.exception.BusinessException;
import com.campovilla.exception.ResourceNotFoundException;
import com.campovilla.model.Cancha;
import com.campovilla.model.Promocion;
import com.campovilla.repository.CanchaRepository;
import com.campovilla.repository.PromocionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class PromocionService {

    @Autowired
    private PromocionRepository promocionRepository;

    @Autowired
    private CanchaRepository canchaRepository;

    // Crear una nueva promoción
    public PromocionDTO crearPromocion(PromocionDTO dto) {
        // Validar fechas
        if (dto.getFechaInicio().isAfter(dto.getFechaFin())) {
            throw new BusinessException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }

        // Validar tipo y valores de descuento
        if (dto.getTipo().equals("DESCUENTO_PORCENTAJE") && 
            (dto.getDescuentoPorcentaje() == null || dto.getDescuentoPorcentaje() <= 0)) {
            throw new BusinessException("Debe especificar un porcentaje de descuento válido");
        }

        if (dto.getTipo().equals("DESCUENTO_FIJO") && 
            (dto.getDescuentoFijo() == null || dto.getDescuentoFijo() <= 0)) {
            throw new BusinessException("Debe especificar un monto de descuento válido");
        }

        // Validar cancha si se especifica
        Cancha cancha = null;
        if (dto.getIdCancha() != null) {
            cancha = canchaRepository.findById(dto.getIdCancha())
                    .orElseThrow(() -> new ResourceNotFoundException("Cancha no encontrada"));
        }

        // Validar código promocional único
        if (dto.getCodigoPromocional() != null && !dto.getCodigoPromocional().isEmpty()) {
            if (promocionRepository.findByCodigoPromocionalAndActivaTrue(dto.getCodigoPromocional()).isPresent()) {
                throw new BusinessException("El código promocional ya existe");
            }
        }

        // Crear la promoción
        Promocion promocion = new Promocion();
        promocion.setNombre(dto.getNombre());
        promocion.setDescripcion(dto.getDescripcion());
        promocion.setTipo(dto.getTipo());
        promocion.setDescuentoPorcentaje(dto.getDescuentoPorcentaje());
        promocion.setDescuentoFijo(dto.getDescuentoFijo());
        promocion.setFechaInicio(dto.getFechaInicio());
        promocion.setFechaFin(dto.getFechaFin());
        promocion.setHoraInicio(dto.getHoraInicio());
        promocion.setHoraFin(dto.getHoraFin());
        promocion.setDiasSemana(dto.getDiasSemana());
        promocion.setCancha(cancha);
        promocion.setTipoCancha(dto.getTipoCancha());
        promocion.setMontoMinimo(dto.getMontoMinimo());
        promocion.setUsosMaximos(dto.getUsosMaximos());
        promocion.setUsosPorUsuario(dto.getUsosPorUsuario() != null ? dto.getUsosPorUsuario() : 1);
        promocion.setUsosActuales(0);
        promocion.setActiva(true);
        promocion.setCodigoPromocional(dto.getCodigoPromocional());
        promocion.setRequiereCodigo(dto.getRequiereCodigo() != null ? dto.getRequiereCodigo() : false);
        promocion.setCreadoPor(dto.getCreadoPor());
        promocion.setPrioridad(dto.getPrioridad() != null ? dto.getPrioridad() : 1);

        promocion = promocionRepository.save(promocion);
        return convertirADTO(promocion);
    }

    // Obtener todas las promociones activas
    public Page<PromocionDTO> obtenerPromocionesActivas(Pageable pageable) {
        return promocionRepository.findByActivaTrue(pageable)
                .map(this::convertirADTO);
    }

    // Obtener promoción por ID
    public PromocionDTO obtenerPromocionPorId(Integer id) {
        Promocion promocion = promocionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Promoción no encontrada"));
        return convertirADTO(promocion);
    }

    // Validar y aplicar código promocional
    public PromocionDTO validarCodigoPromocional(String codigo) {
        Promocion promocion = promocionRepository.findByCodigoPromocionalAndActivaTrue(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("Código promocional no válido"));

        if (!promocion.puedeUsarse()) {
            throw new BusinessException("La promoción no está disponible o ha alcanzado el límite de usos");
        }

        return convertirADTO(promocion);
    }

    // Obtener promociones aplicables para una cancha y fecha
    public List<PromocionDTO> obtenerPromocionesAplicables(Integer idCancha, LocalDate fecha, 
                                                            String horaReserva, Double monto) {
        // Validar cancha
        Cancha cancha = canchaRepository.findById(idCancha)
                .orElseThrow(() -> new ResourceNotFoundException("Cancha no encontrada"));

        // Obtener promociones automáticas (sin código)
        List<Promocion> promocionesAutomaticas = promocionRepository.findPromocionesAutomaticas(fecha);

        // Filtrar promociones aplicables
        return promocionesAutomaticas.stream()
                .filter(promo -> esAplicable(promo, cancha, fecha, horaReserva, monto))
                .sorted((p1, p2) -> p2.getPrioridad().compareTo(p1.getPrioridad()))
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    // Calcular descuento total aplicando la mejor promoción
    public Map<String, Object> calcularMejorDescuento(Integer idCancha, LocalDate fecha, 
                                                       String horaReserva, Double monto, 
                                                       String codigoPromocional) {
        List<PromocionDTO> promocionesAplicables = obtenerPromocionesAplicables(idCancha, fecha, horaReserva, monto);

        // Si hay código promocional, agregarlo
        if (codigoPromocional != null && !codigoPromocional.isEmpty()) {
            try {
                PromocionDTO promoConCodigo = validarCodigoPromocional(codigoPromocional);
                Cancha cancha = canchaRepository.findById(idCancha).orElseThrow();
                Promocion promo = promocionRepository.findById(promoConCodigo.getId()).orElseThrow();
                
                if (esAplicable(promo, cancha, fecha, horaReserva, monto)) {
                    promocionesAplicables.add(promoConCodigo);
                }
            } catch (Exception e) {
                // Código inválido, continuar sin él
            }
        }

        // Calcular el mejor descuento
        PromocionDTO mejorPromocion = null;
        Double mejorDescuento = 0.0;

        for (PromocionDTO dto : promocionesAplicables) {
            Double descuento = 0.0;
            if (dto.getTipo().equals("DESCUENTO_PORCENTAJE")) {
                descuento = monto * (dto.getDescuentoPorcentaje() / 100.0);
            } else if (dto.getTipo().equals("DESCUENTO_FIJO")) {
                descuento = Math.min(dto.getDescuentoFijo(), monto);
            }

            if (descuento > mejorDescuento) {
                mejorDescuento = descuento;
                mejorPromocion = dto;
            }
        }

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("montoOriginal", monto);
        resultado.put("descuento", mejorDescuento);
        resultado.put("montoFinal", monto - mejorDescuento);
        resultado.put("promocionAplicada", mejorPromocion);
        resultado.put("porcentajeAhorro", monto > 0 ? (mejorDescuento / monto) * 100 : 0);

        return resultado;
    }

    // Registrar uso de una promoción
    public void registrarUsoPromocion(Integer idPromocion) {
        Promocion promocion = promocionRepository.findById(idPromocion)
                .orElseThrow(() -> new ResourceNotFoundException("Promoción no encontrada"));

        if (!promocion.puedeUsarse()) {
            throw new BusinessException("La promoción no está disponible");
        }

        promocion.setUsosActuales(promocion.getUsosActuales() + 1);
        promocionRepository.save(promocion);
    }

    // Desactivar promoción
    public void desactivarPromocion(Integer id) {
        Promocion promocion = promocionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Promoción no encontrada"));
        promocion.setActiva(false);
        promocionRepository.save(promocion);
    }

    // Actualizar promoción
    public PromocionDTO actualizarPromocion(Integer id, PromocionDTO dto) {
        Promocion promocion = promocionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Promoción no encontrada"));

        // Actualizar campos permitidos
        if (dto.getNombre() != null) promocion.setNombre(dto.getNombre());
        if (dto.getDescripcion() != null) promocion.setDescripcion(dto.getDescripcion());
        if (dto.getFechaFin() != null) promocion.setFechaFin(dto.getFechaFin());
        if (dto.getUsosMaximos() != null) promocion.setUsosMaximos(dto.getUsosMaximos());
        if (dto.getActiva() != null) promocion.setActiva(dto.getActiva());

        promocion = promocionRepository.save(promocion);
        return convertirADTO(promocion);
    }

    // Verificar si una promoción es aplicable
    private boolean esAplicable(Promocion promo, Cancha cancha, LocalDate fecha, 
                                String horaReserva, Double monto) {
        // Verificar cancha específica
        if (promo.getCancha() != null && !promo.getCancha().getId().equals(cancha.getId())) {
            return false;
        }

        // Verificar tipo de cancha
        if (promo.getTipoCancha() != null && cancha.getTipoCancha() != null 
                && !promo.getTipoCancha().equals(cancha.getTipoCancha().getNombre())) {
            return false;
        }

        // Verificar monto mínimo
        if (promo.getMontoMinimo() != null && monto < promo.getMontoMinimo()) {
            return false;
        }

        // Verificar día de la semana
        if (promo.getDiasSemana() != null && !promo.getDiasSemana().isEmpty()) {
            int diaSemana = fecha.getDayOfWeek().getValue(); // 1=Lunes, 7=Domingo
            if (!promo.getDiasSemana().contains(String.valueOf(diaSemana))) {
                return false;
            }
        }

        // Verificar hora
        if (promo.getHoraInicio() != null && promo.getHoraFin() != null && horaReserva != null) {
            LocalTime hora = LocalTime.parse(horaReserva);
            LocalTime inicio = LocalTime.parse(promo.getHoraInicio());
            LocalTime fin = LocalTime.parse(promo.getHoraFin());
            
            if (hora.isBefore(inicio) || hora.isAfter(fin)) {
                return false;
            }
        }

        return true;
    }

    // Convertir entidad a DTO
    private PromocionDTO convertirADTO(Promocion promocion) {
        PromocionDTO dto = new PromocionDTO();
        dto.setId(promocion.getId());
        dto.setNombre(promocion.getNombre());
        dto.setDescripcion(promocion.getDescripcion());
        dto.setTipo(promocion.getTipo());
        dto.setDescuentoPorcentaje(promocion.getDescuentoPorcentaje());
        dto.setDescuentoFijo(promocion.getDescuentoFijo());
        dto.setFechaInicio(promocion.getFechaInicio());
        dto.setFechaFin(promocion.getFechaFin());
        dto.setHoraInicio(promocion.getHoraInicio());
        dto.setHoraFin(promocion.getHoraFin());
        dto.setDiasSemana(promocion.getDiasSemana());
        dto.setIdCancha(promocion.getCancha() != null ? promocion.getCancha().getId() : null);
        dto.setNombreCancha(promocion.getCancha() != null ? promocion.getCancha().getNombre() : null);
        dto.setTipoCancha(promocion.getTipoCancha());
        dto.setMontoMinimo(promocion.getMontoMinimo());
        dto.setUsosMaximos(promocion.getUsosMaximos());
        dto.setUsosPorUsuario(promocion.getUsosPorUsuario());
        dto.setUsosActuales(promocion.getUsosActuales());
        dto.setActiva(promocion.getActiva());
        dto.setCodigoPromocional(promocion.getCodigoPromocional());
        dto.setRequiereCodigo(promocion.getRequiereCodigo());
        dto.setFechaCreacion(promocion.getFechaCreacion());
        dto.setCreadoPor(promocion.getCreadoPor());
        dto.setPrioridad(promocion.getPrioridad());
        dto.setVigente(promocion.estaVigente());
        dto.setUsosRestantes(promocion.getUsosMaximos() != null ? 
                             promocion.getUsosMaximos() - promocion.getUsosActuales() : null);
        return dto;
    }
}
