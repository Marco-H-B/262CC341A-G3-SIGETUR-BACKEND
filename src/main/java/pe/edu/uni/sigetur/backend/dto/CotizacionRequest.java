package pe.edu.uni.sigetur.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * DTO de entrada para emitir una cotizacion (CUS03).
 * El agente envia la solicitud de origen, su id de agente y los servicios
 * solicitados; el margen comercial y el total los calcula el backend.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CotizacionRequest {
    private Long idSolicitud;
    private Long idAgente;
    private OffsetDateTime fechaVencimiento;
    private List<ItemCotizacionRequest> items;
}
