package pe.edu.uni.sigetur.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.uni.sigetur.backend.model.SolicitudPaquete;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

/** DTO de salida de la solicitud de paquete (datos resueltos del cliente y agente). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudPaqueteResponse {
    private Long idSolicitud;
    private String numeroSolicitud;
    private Long idCliente;
    private String nombreCliente;
    private Boolean esSocio;
    private String destino;
    private Integer numPasajeros;
    private OffsetDateTime fechaPartida;
    private OffsetDateTime fechaRegreso;
    private String categoriaHotel;
    private String preferencias;
    private BigDecimal presupuestoAprox;
    private OffsetDateTime fechaRegistro;
    private String estado;
    private String nombreAgenteAsignado;

    public static SolicitudPaqueteResponse fromEntity(SolicitudPaquete s) {
        return SolicitudPaqueteResponse.builder()
                .idSolicitud(s.getIdSolicitud())
                .numeroSolicitud(s.getNumeroSolicitud())
                .idCliente(s.getCliente() != null ? s.getCliente().getIdPersona() : null)
                .nombreCliente(s.getCliente() != null && s.getCliente().getPersona() != null
                        ? s.getCliente().getPersona().getNombreCompleto() : null)
                .esSocio(s.getCliente() != null ? s.getCliente().getEsSocio() : null)
                .destino(s.getDestino())
                .numPasajeros(s.getNumPasajeros())
                .fechaPartida(s.getFechaPartida())
                .fechaRegreso(s.getFechaRegreso())
                .categoriaHotel(s.getCategoriaHotel())
                .preferencias(s.getPreferencias())
                .presupuestoAprox(s.getPresupuestoAprox())
                .fechaRegistro(s.getFechaRegistro())
                .estado(s.getEstado() != null ? s.getEstado().name() : null)
                .nombreAgenteAsignado(s.getAgenteAsignado() != null
                        && s.getAgenteAsignado().getEmpleado() != null
                        && s.getAgenteAsignado().getEmpleado().getPersona() != null
                        ? s.getAgenteAsignado().getEmpleado().getPersona().getNombreCompleto() : null)
                .build();
    }

    public static List<SolicitudPaqueteResponse> fromEntities(List<SolicitudPaquete> solicitudes) {
        return solicitudes.stream()
                .map(SolicitudPaqueteResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
