package pe.edu.uni.sigetur.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.uni.sigetur.backend.model.enums.TipoComprobante;

import java.math.BigDecimal;

/**
 * DTO de entrada para registrar el pago de una cotizacion aprobada.
 * El codigo de autorizacion y el estado de la transaccion los procesa el backend.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagoRequest {
    private Long idCotizacion;
    private String codigoOperacion;
    private BigDecimal montoTotal;
    private String metodoPago;
    private TipoComprobante tipoComprobante;
}
