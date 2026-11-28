package pe.edu.uni.sigetur.backend.service;

import pe.edu.uni.sigetur.backend.dto.PagoRequest;
import pe.edu.uni.sigetur.backend.dto.PagoResponse;
import pe.edu.uni.sigetur.backend.model.Cotizacion;
import pe.edu.uni.sigetur.backend.model.Pago;
import pe.edu.uni.sigetur.backend.model.enums.EstadoCotizacion;
import pe.edu.uni.sigetur.backend.model.enums.EstadoPago;
import pe.edu.uni.sigetur.backend.repository.CotizacionRepository;
import pe.edu.uni.sigetur.backend.repository.PagoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Logica de negocio de los pagos: el socio paga una cotizacion APROBADA y
 * la cotizacion pasa a estado PAGADA.
 */
@Service
public class PagoService {

    @Autowired
    PagoRepository pagoRepository;

    @Autowired
    CotizacionRepository cotizacionRepository;

    /** Lista los pagos registrados. */
    @Transactional(readOnly = true)
    public List<PagoResponse> getPagos() {
        return PagoResponse.fromEntities(pagoRepository.findAll());
    }

    /** Detalle de un pago. */
    @Transactional(readOnly = true)
    public PagoResponse findPago(Long id) {
        Pago p = pagoRepository.findById(id).orElse(null);
        return (p != null) ? PagoResponse.fromEntity(p) : null;
    }

    /** Registra el pago de una cotizacion APROBADA; la cotizacion pasa a PAGADA. */
    @Transactional
    public PagoResponse insertPago(PagoRequest request) {
        if (request.getIdCotizacion() == null) {
            throw new IllegalArgumentException("Se requiere idCotizacion");
        }

        Cotizacion cotizacion = cotizacionRepository.findById(request.getIdCotizacion()).orElse(null);
        if (cotizacion == null) {
            throw new IllegalArgumentException("No existe la cotizacion " + request.getIdCotizacion());
        }
        if (cotizacion.getEstado() != EstadoCotizacion.APROBADA) {
            throw new IllegalStateException("Solo se puede pagar una cotizacion APROBADA");
        }

        // el monto pagado debe ser el total de la cotizacion
        java.math.BigDecimal monto = (request.getMontoTotal() != null)
                ? request.getMontoTotal()
                : cotizacion.getTotalCotizacion();
        if (monto.compareTo(cotizacion.getTotalCotizacion()) != 0) {
            throw new IllegalArgumentException("El monto pagado debe ser el total de la cotizacion: "
                    + cotizacion.getTotalCotizacion());
        }

        Pago pago = Pago.builder()
                .cotizacion(cotizacion)
                .codigoOperacion(request.getCodigoOperacion())
                .fechaPago(OffsetDateTime.now())
                .montoTotal(monto)
                .metodoPago(request.getMetodoPago() != null ? request.getMetodoPago() : "TARJETA")
                .tipoComprobante(request.getTipoComprobante())
                .estadoTransaccion(EstadoPago.APROBADO)
                .build();

        pago = pagoRepository.save(pago);

        // la cotizacion pagada pasa a estado PAGADA
        cotizacion.setEstado(EstadoCotizacion.PAGADA);
        cotizacionRepository.save(cotizacion);

        return PagoResponse.fromEntity(pago);
    }
}
