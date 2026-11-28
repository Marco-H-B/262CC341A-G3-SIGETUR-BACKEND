package pe.edu.uni.sigetur.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.uni.sigetur.backend.model.Pago;
import pe.edu.uni.sigetur.backend.model.enums.TipoComprobante;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

/** DTO de salida del pago de una cotizacion. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagoResponse {
    private Long idPago;
    private Long idCotizacion;
    private String codigoOperacion;
    private String codigoAutorizacion;
    private OffsetDateTime fechaPago;
    private BigDecimal montoTotal;
    private String metodoPago;
    private TipoComprobante tipoComprobante;
    private String estadoTransaccion;
    private String motivoRechazo;

    public static PagoResponse fromEntity(Pago p) {
        return PagoResponse.builder()
                .idPago(p.getIdPago())
                .idCotizacion(p.getCotizacion() != null ? p.getCotizacion().getIdCotizacion() : null)
                .codigoOperacion(p.getCodigoOperacion())
                .codigoAutorizacion(p.getCodigoAutorizacion())
                .fechaPago(p.getFechaPago())
                .montoTotal(p.getMontoTotal())
                .metodoPago(p.getMetodoPago())
                .tipoComprobante(p.getTipoComprobante())
                .estadoTransaccion(p.getEstadoTransaccion() != null ? p.getEstadoTransaccion().name() : null)
                .motivoRechazo(p.getMotivoRechazo())
                .build();
    }

    public static List<PagoResponse> fromEntities(List<Pago> pagos) {
        return pagos.stream()
                .map(PagoResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
