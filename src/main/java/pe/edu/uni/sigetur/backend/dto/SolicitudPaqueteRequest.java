package pe.edu.uni.sigetur.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * DTO de entrada para registrar una solicitud de paquete.
 * El numero de solicitud y el estado inicial (REGISTRADA) los asigna el backend.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudPaqueteRequest {
    private Long idCliente;
    private String destino;
    private Integer numPasajeros;
    private OffsetDateTime fechaPartida;
    private OffsetDateTime fechaRegreso;
    private String categoriaHotel;
    private String preferencias;
    private BigDecimal presupuestoAprox;
}
