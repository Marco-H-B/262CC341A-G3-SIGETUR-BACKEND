package pe.edu.uni.sigetur.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO de entrada para un servicio incluido en una cotizacion (CUS03).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemCotizacionRequest {
    private Long idServicio;
    private String concepto;
    private Integer cantidad;
    private BigDecimal costoUnitario;
}
