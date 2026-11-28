package pe.edu.uni.sigetur.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.uni.sigetur.backend.model.enums.MotivoCancelacion;

/**
 * DTO de entrada para cancelar una cotizacion (CUS04).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancelacionRequest {
    private MotivoCancelacion motivoCancelacion;
    private String comentario;
}
