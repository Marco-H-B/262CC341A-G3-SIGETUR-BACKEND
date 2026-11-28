package pe.edu.uni.sigetur.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para registrar una observacion (CUS04).
 * El detalle debe tener entre 1 y 500 caracteres.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ObservacionRequest {
    private String detalle;
}
