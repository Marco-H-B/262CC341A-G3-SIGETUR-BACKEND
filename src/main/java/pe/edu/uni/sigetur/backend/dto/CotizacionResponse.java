package pe.edu.uni.sigetur.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.uni.sigetur.backend.model.AgenteReceptivo;
import pe.edu.uni.sigetur.backend.model.Cotizacion;
import pe.edu.uni.sigetur.backend.model.ItemCotizacion;
import pe.edu.uni.sigetur.backend.model.SolicitudPaquete;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO de salida de la cotizacion (lo que ve el socio en el CUS04).
 * No expone las relaciones JPA directas: lleva los datos ya preparados.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CotizacionResponse {
    private Long idCotizacion;
    private String codigoCotizacion;
    private Integer version;
    private Long idSolicitud;
    private String destino;
    private Integer numPasajeros;
    private String nombreAgente;
    private OffsetDateTime fechaEmision;
    private OffsetDateTime fechaVencimiento;
    private BigDecimal margenComercial;
    private BigDecimal costoBaseTotal;
    private BigDecimal totalCotizacion;
    private String estado;
    private String motivoCancelacion;
    private String comentarioCancelacion;
    private OffsetDateTime fechaCancelacion;
    private Long idVersionAnterior;
    private List<ItemCotizacionResponse> items;

    public static CotizacionResponse fromEntity(Cotizacion c, List<ItemCotizacion> items) {
        SolicitudPaquete solicitud = c.getSolicitud();
        AgenteReceptivo agente = c.getAgente();
        return CotizacionResponse.builder()
                .idCotizacion(c.getIdCotizacion())
                .codigoCotizacion(c.getCodigoCotizacion())
                .version(c.getVersion())
                .idSolicitud(solicitud != null ? solicitud.getIdSolicitud() : null)
                .destino(solicitud != null ? solicitud.getDestino() : null)
                .numPasajeros(solicitud != null ? solicitud.getNumPasajeros() : null)
                .nombreAgente(agente != null && agente.getEmpleado() != null
                        && agente.getEmpleado().getPersona() != null
                        ? agente.getEmpleado().getPersona().getNombreCompleto() : null)
                .fechaEmision(c.getFechaEmision())
                .fechaVencimiento(c.getFechaVencimiento())
                .margenComercial(c.getMargenComercial())
                .costoBaseTotal(c.getCostoBaseTotal())
                .totalCotizacion(c.getTotalCotizacion())
                .estado(c.getEstado() != null ? c.getEstado().name() : null)
                .motivoCancelacion(c.getMotivoCancelacion() != null ? c.getMotivoCancelacion().name() : null)
                .comentarioCancelacion(c.getComentarioCancelacion())
                .fechaCancelacion(c.getFechaCancelacion())
                .idVersionAnterior(c.getVersionAnterior() != null ? c.getVersionAnterior().getIdCotizacion() : null)
                .items(ItemCotizacionResponse.fromEntities(items))
                .build();
    }

    public static CotizacionResponse fromEntity(Cotizacion c) {
        return fromEntity(c, List.of());
    }

    public static List<CotizacionResponse> fromEntities(List<Cotizacion> cotizaciones) {
        return cotizaciones.stream()
                .map(CotizacionResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
