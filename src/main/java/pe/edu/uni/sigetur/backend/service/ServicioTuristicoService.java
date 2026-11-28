package pe.edu.uni.sigetur.backend.service;

import pe.edu.uni.sigetur.backend.dto.ServicioTuristicoRequest;
import pe.edu.uni.sigetur.backend.dto.ServicioTuristicoResponse;
import pe.edu.uni.sigetur.backend.model.ServicioTuristico;
import pe.edu.uni.sigetur.backend.model.enums.CategoriaServicio;
import pe.edu.uni.sigetur.backend.repository.ServicioTuristicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Logica de negocio del catalogo de servicios turisticos
 * (administracion del catalogo que usan las cotizaciones).
 */
@Service
public class ServicioTuristicoService {

    @Autowired
    ServicioTuristicoRepository servicioTuristicoRepository;

    /** Lista servicios por categoria (o todo el catalogo). */
    @Transactional(readOnly = true)
    public List<ServicioTuristicoResponse> getServicios(CategoriaServicio categoria) {
        List<ServicioTuristico> lista = (categoria == null)
                ? servicioTuristicoRepository.findAll()
                : servicioTuristicoRepository.findByCategoriaAndEstadoDisponibleTrue(categoria);
        return ServicioTuristicoResponse.fromEntities(lista);
    }

    /** Detalle de un servicio. */
    @Transactional(readOnly = true)
    public ServicioTuristicoResponse findServicio(Long id) {
        ServicioTuristico s = servicioTuristicoRepository.findById(id).orElse(null);
        return (s != null) ? ServicioTuristicoResponse.fromEntity(s) : null;
    }

    /** Registra un nuevo servicio en el catalogo. */
    @Transactional
    public ServicioTuristicoResponse insertServicio(ServicioTuristicoRequest request) {
        if (request.getNombreServicio() == null || request.getNombreServicio().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del servicio es obligatorio");
        }
        if (request.getCostoBase() == null || request.getCostoBase().signum() < 0) {
            throw new IllegalArgumentException("El costo base debe ser un monto valido");
        }

        ServicioTuristico servicio = ServicioTuristico.builder()
                .nombreServicio(request.getNombreServicio())
                .proveedor(request.getProveedor())
                .costoBase(request.getCostoBase())
                .categoria(request.getCategoria())
                .estadoDisponible(request.getEstadoDisponible() != null ? request.getEstadoDisponible() : Boolean.TRUE)
                .descripcion(request.getDescripcion())
                .build();

        servicio = servicioTuristicoRepository.save(servicio);
        return ServicioTuristicoResponse.fromEntity(servicio);
    }

    /** Habilita o deshabilita un servicio del catalogo. */
    @Transactional
    public ServicioTuristicoResponse cambiarDisponibilidad(Long id, Boolean disponible) {
        ServicioTuristico s = servicioTuristicoRepository.findById(id).orElse(null);
        if (s == null) {
            return null;
        }
        s.setEstadoDisponible(disponible);
        return ServicioTuristicoResponse.fromEntity(servicioTuristicoRepository.save(s));
    }
}
