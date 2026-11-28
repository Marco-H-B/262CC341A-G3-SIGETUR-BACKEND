package pe.edu.uni.sigetur.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.uni.sigetur.backend.model.ItemCotizacion;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO de salida de un servicio incluido en la cotizacion.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemCotizacionResponse {
    private Long idItem;
    private Long idServicio;
    private String nombreServicio;
    private String concepto;
    private Integer cantidad;
    private BigDecimal costoUnitario;
    private BigDecimal subtotal;

    public static ItemCotizacionResponse fromEntity(ItemCotizacion item) {
        return ItemCotizacionResponse.builder()
                .idItem(item.getIdItem())
                .idServicio(item.getServicio() != null ? item.getServicio().getIdServicio() : null)
                .nombreServicio(item.getServicio() != null ? item.getServicio().getNombreServicio() : null)
                .concepto(item.getConcepto())
                .cantidad(item.getCantidad())
                .costoUnitario(item.getCostoUnitario())
                .subtotal(item.getSubtotal())
                .build();
    }

    public static List<ItemCotizacionResponse> fromEntities(List<ItemCotizacion> items) {
        return items.stream()
                .map(ItemCotizacionResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
