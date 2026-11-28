package pe.edu.uni.sigetur.backend.service;

import pe.edu.uni.sigetur.backend.dto.SolicitudPaqueteRequest;
import pe.edu.uni.sigetur.backend.dto.SolicitudPaqueteResponse;
import pe.edu.uni.sigetur.backend.model.Cliente;
import pe.edu.uni.sigetur.backend.model.SolicitudPaquete;
import pe.edu.uni.sigetur.backend.model.enums.EstadoSolicitud;
import pe.edu.uni.sigetur.backend.repository.ClienteRepository;
import pe.edu.uni.sigetur.backend.repository.SolicitudPaqueteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Logica de negocio de las solicitudes de paquete (CUS01: el cliente registra
 * su solicitud; el agente la atiende y asigna).
 */
@Service
public class SolicitudPaqueteService {

    @Autowired
    SolicitudPaqueteRepository solicitudPaqueteRepository;

    @Autowired
    ClienteRepository clienteRepository;

    /** Lista solicitudes por estado (o todas). */
    @Transactional(readOnly = true)
    public List<SolicitudPaqueteResponse> getSolicitudes(EstadoSolicitud estado) {
        List<SolicitudPaquete> lista = (estado == null)
                ? solicitudPaqueteRepository.findAll()
                : solicitudPaqueteRepository.findByEstadoOrderByFechaRegistroDesc(estado);
        return SolicitudPaqueteResponse.fromEntities(lista);
    }

    /** Detalle de una solicitud. */
    @Transactional(readOnly = true)
    public SolicitudPaqueteResponse findSolicitud(Long id) {
        SolicitudPaquete s = solicitudPaqueteRepository.findById(id).orElse(null);
        return (s != null) ? SolicitudPaqueteResponse.fromEntity(s) : null;
    }

    /** CUS01: el cliente registra una solicitud de paquete turistico. */
    @Transactional
    public SolicitudPaqueteResponse insertSolicitud(SolicitudPaqueteRequest request) {
        if (request.getIdCliente() == null) {
            throw new IllegalArgumentException("Se requiere idCliente");
        }
        if (request.getDestino() == null || request.getDestino().trim().isEmpty()) {
            throw new IllegalArgumentException("El destino es obligatorio");
        }
        if (request.getFechaPartida() != null && request.getFechaPartida().isBefore(OffsetDateTime.now())) {
            throw new IllegalArgumentException("La fecha de partida no puede ser pasada");
        }

        Cliente cliente = clienteRepository.findById(request.getIdCliente()).orElse(null);
        if (cliente == null) {
            throw new IllegalArgumentException("No existe el cliente " + request.getIdCliente());
        }

        // numero correlativo: SOL-0001, SOL-0002 ...
        String numero = String.format("SOL-%04d", solicitudPaqueteRepository.count() + 1);

        SolicitudPaquete solicitud = SolicitudPaquete.builder()
                .numeroSolicitud(numero)
                .cliente(cliente)
                .destino(request.getDestino())
                .numPasajeros(request.getNumPasajeros() != null ? request.getNumPasajeros() : 1)
                .fechaPartida(request.getFechaPartida())
                .fechaRegreso(request.getFechaRegreso())
                .categoriaHotel(request.getCategoriaHotel())
                .preferencias(request.getPreferencias())
                .presupuestoAprox(request.getPresupuestoAprox())
                .fechaRegistro(OffsetDateTime.now())
                .estado(EstadoSolicitud.REGISTRADA)
                .build();

        solicitud = solicitudPaqueteRepository.save(solicitud);
        return SolicitudPaqueteResponse.fromEntity(solicitud);
    }

    /** El agente asignado toma la solicitud y pasa a atenderla (CUS02). */
    @Transactional
    public SolicitudPaqueteResponse atenderSolicitud(Long id) {
        SolicitudPaquete s = solicitudPaqueteRepository.findById(id).orElse(null);
        if (s == null) {
            return null;
        }
        if (s.getEstado() != EstadoSolicitud.REGISTRADA) {
            throw new IllegalStateException("Solo se puede atender una solicitud REGISTRADA");
        }
        s.setEstado(EstadoSolicitud.ATENDIDA);
        return SolicitudPaqueteResponse.fromEntity(solicitudPaqueteRepository.save(s));
    }
}
