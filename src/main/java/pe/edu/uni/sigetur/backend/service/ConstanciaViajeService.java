package pe.edu.uni.sigetur.backend.service;

import pe.edu.uni.sigetur.backend.dto.ConstanciaViajeRequest;
import pe.edu.uni.sigetur.backend.dto.ConstanciaViajeResponse;
import pe.edu.uni.sigetur.backend.model.ConstanciaViaje;
import pe.edu.uni.sigetur.backend.model.Pago;
import pe.edu.uni.sigetur.backend.model.enums.EstadoPago;
import pe.edu.uni.sigetur.backend.repository.ConstanciaViajeRepository;
import pe.edu.uni.sigetur.backend.repository.PagoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Logica de negocio de las constancias de viaje: se emiten sobre un pago
 * APROBADO y llevan codigo voucher unico y codigo QR.
 */
@Service
public class ConstanciaViajeService {

    @Autowired
    ConstanciaViajeRepository constanciaViajeRepository;

    @Autowired
    PagoRepository pagoRepository;

    /** Lista las constancias emitidas. */
    @Transactional(readOnly = true)
    public List<ConstanciaViajeResponse> getConstancias() {
        return ConstanciaViajeResponse.fromEntities(constanciaViajeRepository.findAll());
    }

    /** Detalle de una constancia. */
    @Transactional(readOnly = true)
    public ConstanciaViajeResponse findConstancia(Long id) {
        ConstanciaViaje c = constanciaViajeRepository.findById(id).orElse(null);
        return (c != null) ? ConstanciaViajeResponse.fromEntity(c) : null;
    }

    /** Emite la constancia de viaje de un pago APROBADO. */
    @Transactional
    public ConstanciaViajeResponse emitirConstancia(ConstanciaViajeRequest request) {
        if (request == null || request.getIdPago() == null) {
            throw new IllegalArgumentException("Se requiere idPago");
        }

        Pago pago = pagoRepository.findById(request.getIdPago()).orElse(null);
        if (pago == null) {
            throw new IllegalArgumentException("No existe el pago " + request.getIdPago());
        }
        if (pago.getEstadoTransaccion() != EstadoPago.APROBADO) {
            throw new IllegalStateException("Solo se emite constancia de un pago APROBADO");
        }

        String voucher = "VCH-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();

        ConstanciaViaje constancia = ConstanciaViaje.builder()
                .pago(pago)
                .codigoVoucher(voucher)
                .fechaEmision(OffsetDateTime.now())
                .detalleServicios(request.getDetalleServicios() != null
                        ? request.getDetalleServicios()
                        : "Constancia por pago " + pago.getCodigoOperacion())
                .codigoQr("QR:" + voucher)
                .build();

        constancia = constanciaViajeRepository.save(constancia);
        return ConstanciaViajeResponse.fromEntity(constancia);
    }
}
