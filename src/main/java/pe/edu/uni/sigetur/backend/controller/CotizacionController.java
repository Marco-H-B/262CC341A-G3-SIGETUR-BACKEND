package pe.edu.uni.sigetur.backend.controller;

import pe.edu.uni.sigetur.backend.dto.CotizacionRequest;
import pe.edu.uni.sigetur.backend.dto.CotizacionResponse;
import pe.edu.uni.sigetur.backend.dto.ObservacionRequest;
import pe.edu.uni.sigetur.backend.dto.CancelacionRequest;
import pe.edu.uni.sigetur.backend.model.enums.EstadoCotizacion;
import pe.edu.uni.sigetur.backend.service.CotizacionService;
import pe.edu.uni.sigetur.backend.util.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST de cotizaciones (CUS03 emitir y CUS04 evaluar). Documentada en Swagger.
 */
@RestController
@RequestMapping(path = "api/v1/cotizaciones")
public class CotizacionController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    CotizacionService cotizacionService;

    /** GET /api/v1/cotizaciones?estado=EMITIDA --- lista por estado (sin filtro: todas). */
    @GetMapping
    public ResponseEntity<?> getCotizaciones(
            @RequestParam(value = "estado", required = false) EstadoCotizacion estado) {
        List<CotizacionResponse> lista;
        try {
            lista = cotizacionService.getCotizaciones(estado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        } catch (Exception e) {
            logger.error("Error Inesperado", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        }
        if (lista.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ErrorResponse.builder()
                            .message("Lista vacia de Cotizaciones" + (estado != null ? " con estado " + estado : ""))
                            .build());
        }
        return ResponseEntity.ok(lista);
    }

    /** GET /api/v1/cotizaciones/{id} --- detalle con items. */
    @GetMapping(path = "/{id}")
    public ResponseEntity<?> getCotizacion(@PathVariable("id") Long id) {
        CotizacionResponse cotizacionResponse;
        try {
            cotizacionResponse = cotizacionService.findCotizacion(id);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        } catch (Exception e) {
            logger.error("Error Inesperado", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        }
        if (cotizacionResponse == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ErrorResponse.builder().message("No se ubico la Cotizacion " + id).build());
        }
        return ResponseEntity.ok(cotizacionResponse);
    }

    /** POST /api/v1/cotizaciones --- CUS03: emitir una nueva cotizacion. */
    @PostMapping
    public ResponseEntity<?> insertCotizacion(@RequestBody CotizacionRequest request) {
        logger.info(">insert " + request);
        CotizacionResponse cotizacionResponse;
        try {
            cotizacionResponse = cotizacionService.insertCotizacion(request);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        } catch (Exception e) {
            logger.error("Error Inesperado", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        }
        return ResponseEntity.ok(cotizacionResponse);
    }

    /** PUT /api/v1/cotizaciones/{id}/aprobar --- CUS04: aprobar ( valida vigencia ). */
    @PutMapping(path = "/{id}/aprobar")
    public ResponseEntity<?> aprobarCotizacion(@PathVariable("id") Long id) {
        CotizacionResponse cotizacionResponse;
        try {
            cotizacionResponse = cotizacionService.aprobarCotizacion(id);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        } catch (Exception e) {
            logger.error("Error Inesperado", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        }
        if (cotizacionResponse == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ErrorResponse.builder().message("No se ubico la Cotizacion " + id).build());
        }
        return ResponseEntity.ok(cotizacionResponse);
    }

    /** PUT /api/v1/cotizaciones/{id}/observar --- CUS04.1: registrar observacion. */
    @PutMapping(path = "/{id}/observar")
    public ResponseEntity<?> observarCotizacion(
            @PathVariable("id") Long id, @RequestBody ObservacionRequest request) {
        CotizacionResponse cotizacionResponse;
        try {
            cotizacionResponse = cotizacionService.registrarObservacion(id, request);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        } catch (Exception e) {
            logger.error("Error Inesperado", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        }
        if (cotizacionResponse == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ErrorResponse.builder().message("No se ubico la Cotizacion " + id).build());
        }
        return ResponseEntity.ok(cotizacionResponse);
    }

    /** PUT /api/v1/cotizaciones/{id}/cancelar --- CUS04.2: cancelar con motivo. */
    @PutMapping(path = "/{id}/cancelar")
    public ResponseEntity<?> cancelarCotizacion(
            @PathVariable("id") Long id, @RequestBody CancelacionRequest request) {
        CotizacionResponse cotizacionResponse;
        try {
            cotizacionResponse = cotizacionService.cancelarCotizacion(id, request);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        } catch (Exception e) {
            logger.error("Error Inesperado", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        }
        if (cotizacionResponse == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ErrorResponse.builder().message("No se ubico la Cotizacion " + id).build());
        }
        return ResponseEntity.ok(cotizacionResponse);
    }

    /** PUT /api/v1/cotizaciones/{id}/reajustar --- CUS03.1: nueva version REAJUSTADA. */
    @PutMapping(path = "/{id}/reajustar")
    public ResponseEntity<?> reajustarCotizacion(
            @PathVariable("id") Long id, @RequestBody CotizacionRequest request) {
        logger.info(">reajustar " + id);
        CotizacionResponse cotizacionResponse;
        try {
            cotizacionResponse = cotizacionService.reajustarCotizacion(id, request);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        } catch (Exception e) {
            logger.error("Error Inesperado", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        }
        if (cotizacionResponse == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ErrorResponse.builder().message("No se ubico la Cotizacion " + id).build());
        }
        return ResponseEntity.ok(cotizacionResponse);
    }
}
