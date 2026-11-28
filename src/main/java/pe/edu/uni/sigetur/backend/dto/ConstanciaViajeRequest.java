package pe.edu.uni.sigetur.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para emitir la constancia de viaje de un pago aprobado.
 * El codigo voucher y el codigo QR los genera el backend.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConstanciaViajeRequest {
    private Long idPago;
    private String detalleServicios;
}
