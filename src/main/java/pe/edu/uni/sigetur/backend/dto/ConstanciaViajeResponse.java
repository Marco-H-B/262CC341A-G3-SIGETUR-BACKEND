package pe.edu.uni.sigetur.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.uni.sigetur.backend.model.ConstanciaViaje;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

/** DTO de salida de la constancia de viaje. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConstanciaViajeResponse {
    private Long idConstancia;
    private Long idPago;
    private String codigoVoucher;
    private OffsetDateTime fechaEmision;
    private String detalleServicios;
    private String codigoQr;

    public static ConstanciaViajeResponse fromEntity(ConstanciaViaje c) {
        return ConstanciaViajeResponse.builder()
                .idConstancia(c.getIdConstancia())
                .idPago(c.getPago() != null ? c.getPago().getIdPago() : null)
                .codigoVoucher(c.getCodigoVoucher())
                .fechaEmision(c.getFechaEmision())
                .detalleServicios(c.getDetalleServicios())
                .codigoQr(c.getCodigoQr())
                .build();
    }

    public static List<ConstanciaViajeResponse> fromEntities(List<ConstanciaViaje> constancias) {
        return constancias.stream()
                .map(ConstanciaViajeResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
