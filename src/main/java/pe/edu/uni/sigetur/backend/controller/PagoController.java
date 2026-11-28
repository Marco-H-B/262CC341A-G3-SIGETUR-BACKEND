package pe.edu.uni.sigetur.backend.controller;

import pe.edu.uni.sigetur.backend.dto.PagoRequest;
import pe.edu.uni.sigetur.backend.dto.PagoResponse;
import pe.edu.uni.sigetur.backend.service.PagoService;
import pe.edu.uni.sigetur.backend.util.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** API REST de pagos de cotizaciones. */
@RestController
@RequestMapping(path = "api/v1/pagos")
public class PagoController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    PagoService pagoService;

    /** GET /api/v1/pagos */
    @GetMapping
    public ResponseEntity<?> getPagos() {
        List<PagoResponse> lista;
        try {
            lista = pagoService.getPagos();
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
                    .body(ErrorResponse.builder().message("Lista vacia de Pagos").build());
        }
        return ResponseEntity.ok(lista);
    }

    /** GET /api/v1/pagos/{id} */
    @GetMapping(path = "/{id}")
    public ResponseEntity<?> getPago(@PathVariable("id") Long id) {
        PagoResponse response;
        try {
            response = pagoService.findPago(id);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        } catch (Exception e) {
            logger.error("Error Inesperado", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        }
        if (response == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ErrorResponse.builder().message("No se ubico el Pago " + id).build());
        }
        return ResponseEntity.ok(response);
    }

    /** POST /api/v1/pagos --- paga una cotizacion APROBADA (pasa a PAGADA). */
    @PostMapping
    public ResponseEntity<?> insertPago(@RequestBody PagoRequest request) {
        logger.info(">insert " + request);
        PagoResponse response;
        try {
            response = pagoService.insertPago(request);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        } catch (Exception e) {
            logger.error("Error Inesperado", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        }
        return ResponseEntity.ok(response);
    }
}
