package pe.edu.uni.sigetur.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.uni.sigetur.backend.model.enums.CategoriaServicio;

import java.math.BigDecimal;

/** DTO de entrada para registrar un servicio turistico en el catalogo. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServicioTuristicoRequest {
    private String nombreServicio;
    private String proveedor;
    private BigDecimal costoBase;
    private CategoriaServicio categoria;
    private Boolean estadoDisponible;
    private String descripcion;
}
