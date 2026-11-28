package pe.edu.uni.sigetur.backend.service;

import pe.edu.uni.sigetur.backend.dto.CotizacionRequest;
import pe.edu.uni.sigetur.backend.dto.CotizacionResponse;
import pe.edu.uni.sigetur.backend.dto.ItemCotizacionRequest;
import pe.edu.uni.sigetur.backend.dto.ObservacionRequest;
import pe.edu.uni.sigetur.backend.dto.CancelacionRequest;
import pe.edu.uni.sigetur.backend.model.AgenteReceptivo;
import pe.edu.uni.sigetur.backend.model.Cotizacion;
import pe.edu.uni.sigetur.backend.model.ItemCotizacion;
import pe.edu.uni.sigetur.backend.model.Observacion;
import pe.edu.uni.sigetur.backend.model.ServicioTuristico;
import pe.edu.uni.sigetur.backend.model.SolicitudPaquete;
import pe.edu.uni.sigetur.backend.model.enums.EstadoCotizacion;
import pe.edu.uni.sigetur.backend.repository.AgenteReceptivoRepository;
import pe.edu.uni.sigetur.backend.repository.CotizacionRepository;
import pe.edu.uni.sigetur.backend.repository.ItemCotizacionRepository;
import pe.edu.uni.sigetur.backend.repository.ObservacionRepository;
import pe.edu.uni.sigetur.backend.repository.ServicioTuristicoRepository;
import pe.edu.uni.sigetur.backend.repository.SolicitudPaqueteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Logica de negocio de las cotizaciones (CUS03 emitir y CUS04 evaluar).
 * Reglas: margen comercial fijo del 15% (RN06), vigencia de 7 dias y
 * transiciones de estado del enum estado_cotizacion.
 */
@Service
public class CotizacionService {

    private static final BigDecimal MARGEN_COMERCIAL = new BigDecimal("0.15"); // RN06

    @Autowired
    CotizacionRepository cotizacionRepository;

    @Autowired
    SolicitudPaqueteRepository solicitudPaqueteRepository;

    @Autowired
    ItemCotizacionRepository itemCotizacionRepository;

    @Autowired
    ServicioTuristicoRepository servicioTuristicoRepository;

    @Autowired
    AgenteReceptivoRepository agenteReceptivoRepository;

    @Autowired
    ObservacionRepository observacionRepository;

    /** Lista las cotizaciones por estado (las que evalua el socio en el CUS04). */
    @Transactional(readOnly = true)
    public List<CotizacionResponse> getCotizaciones(EstadoCotizacion estado) {
        List<Cotizacion> lista = (estado == null)
                ? cotizacionRepository.findAll()
                : cotizacionRepository.findByEstadoOrderByFechaEmisionDesc(estado);
        return CotizacionResponse.fromEntities(lista);
    }

    /** Detalle de una cotizacion con sus items. */
    @Transactional(readOnly = true)
    public CotizacionResponse findCotizacion(Long id) {
        Cotizacion c = cotizacionRepository.findById(id).orElse(null);
        if (c == null) {
            return null;
        }
        List<ItemCotizacion> items = itemCotizacionRepository.findByCotizacionIdCotizacion(id);
        return CotizacionResponse.fromEntity(c, items);
    }

    /** CUS03: el agente emite una cotizacion sobre una solicitud atendida. */
    @Transactional
    public CotizacionResponse insertCotizacion(CotizacionRequest request) {
        if (request.getIdSolicitud() == null || request.getIdAgente() == null) {
            throw new IllegalArgumentException("Se requiere idSolicitud e idAgente");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("La cotizacion debe incluir al menos un servicio");
        }

        SolicitudPaquete solicitud = solicitudPaqueteRepository.findById(request.getIdSolicitud()).orElse(null);
        if (solicitud == null) {
            throw new IllegalArgumentException("No existe la solicitud " + request.getIdSolicitud());
        }
        AgenteReceptivo agente = agenteReceptivoRepository.findById(request.getIdAgente()).orElse(null);
        if (agente == null) {
            throw new IllegalArgumentException("No existe el agente " + request.getIdAgente());
        }

        // codigo derivado de la solicitud: SOL-0001 -> CT-0001
        String codigo = solicitud.getNumeroSolicitud().replaceFirst("^SOL", "CT");
        Integer version = 1;
        Cotizacion ultima = cotizacionRepository
                .findTopByCodigoCotizacionOrderByVersionDesc(codigo).orElse(null);
        if (ultima != null) {
            version = ultima.getVersion() + 1;
        }

        Cotizacion cotizacion = Cotizacion.builder()
                .codigoCotizacion(codigo)
                .version(version)
                .solicitud(solicitud)
                .agente(agente)
                .fechaEmision(OffsetDateTime.now())
                .fechaVencimiento(request.getFechaVencimiento() != null
                        ? request.getFechaVencimiento()
                        : OffsetDateTime.now().plusDays(7))
                .margenComercial(MARGEN_COMERCIAL)
                .estado(EstadoCotizacion.EMITIDA)
                .build();
        if (ultima != null) {
            cotizacion.setVersionAnterior(ultima);
        }

        // items: subtotal por servicio y costo base total
        BigDecimal costoBaseTotal = BigDecimal.ZERO;
        List<ItemCotizacion> items = new ArrayList<>();
        for (ItemCotizacionRequest itemRequest : request.getItems()) {
            ServicioTuristico servicio = servicioTuristicoRepository
                    .findById(itemRequest.getIdServicio()).orElse(null);
            if (servicio == null) {
                throw new IllegalArgumentException("No existe el servicio " + itemRequest.getIdServicio());
            }
            int cantidad = (itemRequest.getCantidad() != null && itemRequest.getCantidad() > 0)
                    ? itemRequest.getCantidad() : 1;
            BigDecimal costoUnitario = (itemRequest.getCostoUnitario() != null
                    && itemRequest.getCostoUnitario().signum() >= 0)
                    ? itemRequest.getCostoUnitario()
                    : servicio.getCostoBase();
            BigDecimal subtotal = costoUnitario.multiply(BigDecimal.valueOf(cantidad));
            items.add(ItemCotizacion.builder()
                    .cotizacion(cotizacion)
                    .servicio(servicio)
                    .concepto(itemRequest.getConcepto() != null
                            ? itemRequest.getConcepto()
                            : servicio.getNombreServicio())
                    .cantidad(cantidad)
                    .costoUnitario(costoUnitario)
                    .subtotal(subtotal)
                    .build());
            costoBaseTotal = costoBaseTotal.add(subtotal);
        }

        // total con margen comercial fijo del 15% (RN06)
        cotizacion.setCostoBaseTotal(costoBaseTotal);
        cotizacion.setTotalCotizacion(costoBaseTotal
                .multiply(BigDecimal.ONE.add(MARGEN_COMERCIAL))
                .setScale(2, RoundingMode.HALF_UP));

        cotizacion = cotizacionRepository.save(cotizacion);
        items = itemCotizacionRepository.saveAll(items);

        return CotizacionResponse.fromEntity(cotizacion, items);
    }

    /** CUS04: el socio aprueba la cotizacion; si ya vencio pasa a VENCIDA. */
    @Transactional
    public CotizacionResponse aprobarCotizacion(Long id) {
        Cotizacion c = cotizacionRepository.findById(id).orElse(null);
        if (c == null) {
            return null;
        }
        if (c.getEstado() != EstadoCotizacion.EMITIDA && c.getEstado() != EstadoCotizacion.REAJUSTADA) {
            throw new IllegalStateException("Solo se puede aprobar una cotizacion EMITIDA o REAJUSTADA");
        }
        if (c.getFechaVencimiento() != null && c.getFechaVencimiento().isBefore(OffsetDateTime.now())) {
            c.setEstado(EstadoCotizacion.VENCIDA);
            c.setMotivoVencimiento("Se aprobo fuera de la fecha de vencimiento");
        } else {
            c.setEstado(EstadoCotizacion.APROBADA);
        }
        return CotizacionResponse.fromEntity(cotizacionRepository.save(c),
                itemCotizacionRepository.findByCotizacionIdCotizacion(id));
    }

    /** CUS04.1: el socio registra una observacion (1 a 500 caracteres). */
    @Transactional
    public CotizacionResponse registrarObservacion(Long id, ObservacionRequest request) {
        if (request == null || request.getDetalle() == null
                || request.getDetalle().trim().isEmpty()) {
            throw new IllegalArgumentException("El detalle de la observacion es obligatorio");
        }
        if (request.getDetalle().length() > 500) {
            throw new IllegalArgumentException("La observacion no puede superar 500 caracteres");
        }
        Cotizacion c = cotizacionRepository.findById(id).orElse(null);
        if (c == null) {
            return null;
        }
        if (c.getEstado() != EstadoCotizacion.EMITIDA && c.getEstado() != EstadoCotizacion.REAJUSTADA) {
            throw new IllegalStateException("Solo se puede observar una cotizacion EMITIDA o REAJUSTADA");
        }
        c.setEstado(EstadoCotizacion.OBSERVADA);
        Cotizacion guardada = cotizacionRepository.save(c);
        observacionRepository.save(Observacion.builder()
                .cotizacion(guardada)
                .detalleObservacion(request.getDetalle().trim())
                .remitente("SOCIO")
                .build());
        return CotizacionResponse.fromEntity(guardada,
                itemCotizacionRepository.findByCotizacionIdCotizacion(id));
    }

    /** CUS04.2: el socio cancela con un motivo del enum motivo_cancelacion. */
    @Transactional
    public CotizacionResponse cancelarCotizacion(Long id, CancelacionRequest request) {
        if (request == null || request.getMotivoCancelacion() == null) {
            throw new IllegalArgumentException("El motivo de cancelacion es obligatorio");
        }
        Cotizacion c = cotizacionRepository.findById(id).orElse(null);
        if (c == null) {
            return null;
        }
        if (c.getEstado() == EstadoCotizacion.CANCELADA || c.getEstado() == EstadoCotizacion.PAGADA) {
            throw new IllegalStateException("La cotizacion ya esta " + c.getEstado());
        }
        c.setEstado(EstadoCotizacion.CANCELADA);
        c.setMotivoCancelacion(request.getMotivoCancelacion());
        c.setComentarioCancelacion(request.getComentario());
        c.setFechaCancelacion(OffsetDateTime.now());
        return CotizacionResponse.fromEntity(cotizacionRepository.save(c),
                itemCotizacionRepository.findByCotizacionIdCotizacion(id));
    }

    /** CUS03.1: el agente reajusta una cotizacion OBSERVADA creando una nueva version. */
    @Transactional
    public CotizacionResponse reajustarCotizacion(Long id, CotizacionRequest request) {
        Cotizacion original = cotizacionRepository.findById(id).orElse(null);
        if (original == null) {
            return null;
        }
        if (original.getEstado() != EstadoCotizacion.OBSERVADA) {
            throw new IllegalStateException("Solo se puede reajustar una cotizacion OBSERVADA");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("El reajuste debe incluir al menos un servicio");
        }

        // nueva version sobre el mismo codigo
        Cotizacion reajuste = Cotizacion.builder()
                .codigoCotizacion(original.getCodigoCotizacion())
                .version(original.getVersion() + 1)
                .solicitud(original.getSolicitud())
                .agente(original.getAgente())
                .versionAnterior(original)
                .fechaEmision(OffsetDateTime.now())
                .fechaVencimiento(OffsetDateTime.now().plusDays(7))
                .margenComercial(original.getMargenComercial())
                .estado(EstadoCotizacion.REAJUSTADA)
                .build();

        BigDecimal costoBaseTotal = BigDecimal.ZERO;
        List<ItemCotizacion> items = new ArrayList<>();
        for (ItemCotizacionRequest itemRequest : request.getItems()) {
            ServicioTuristico servicio = servicioTuristicoRepository
                    .findById(itemRequest.getIdServicio()).orElse(null);
            if (servicio == null) {
                throw new IllegalArgumentException("No existe el servicio " + itemRequest.getIdServicio());
            }
            int cantidad = (itemRequest.getCantidad() != null && itemRequest.getCantidad() > 0)
                    ? itemRequest.getCantidad() : 1;
            BigDecimal costoUnitario = (itemRequest.getCostoUnitario() != null
                    && itemRequest.getCostoUnitario().signum() >= 0)
                    ? itemRequest.getCostoUnitario()
                    : servicio.getCostoBase();
            BigDecimal subtotal = costoUnitario.multiply(BigDecimal.valueOf(cantidad));
            items.add(ItemCotizacion.builder()
                    .cotizacion(reajuste)
                    .servicio(servicio)
                    .concepto(itemRequest.getConcepto() != null
                            ? itemRequest.getConcepto()
                            : servicio.getNombreServicio())
                    .cantidad(cantidad)
                    .costoUnitario(costoUnitario)
                    .subtotal(subtotal)
                    .build());
            costoBaseTotal = costoBaseTotal.add(subtotal);
        }

        reajuste.setCostoBaseTotal(costoBaseTotal);
        reajuste.setTotalCotizacion(costoBaseTotal
                .multiply(BigDecimal.ONE.add(reajuste.getMargenComercial()))
                .setScale(2, RoundingMode.HALF_UP));

        reajuste = cotizacionRepository.save(reajuste);
        items = itemCotizacionRepository.saveAll(items);

        return CotizacionResponse.fromEntity(reajuste, items);
    }
}
