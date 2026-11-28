package pe.edu.uni.sigetur.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.uni.sigetur.backend.model.ServicioTuristico;
import pe.edu.uni.sigetur.backend.model.enums.CategoriaServicio;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/** DTO de salida del catalogo de servicios turisticos. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServicioTuristicoResponse {
    private Long idServicio;
    private String nombreServicio;
    private String proveedor;
    private BigDecimal costoBase;
    private CategoriaServicio categoria;
    private Boolean estadoDisponible;
    private String descripcion;

    public static ServicioTuristicoResponse fromEntity(ServicioTuristico s) {
        return ServicioTuristicoResponse.builder()
                .idServicio(s.getIdServicio())
                .nombreServicio(s.getNombreServicio())
                .proveedor(s.getProveedor())
                .costoBase(s.getCostoBase())
                .categoria(s.getCategoria())
                .estadoDisponible(s.getEstadoDisponible())
                .descripcion(s.getDescripcion())
                .build();
    }

    public static List<ServicioTuristicoResponse> fromEntities(List<ServicioTuristico> servicios) {
        return servicios.stream()
                .map(ServicioTuristicoResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
