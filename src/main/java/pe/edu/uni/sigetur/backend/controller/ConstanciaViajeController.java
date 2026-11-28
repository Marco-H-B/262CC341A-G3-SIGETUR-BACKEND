package pe.edu.uni.sigetur.backend.controller;

import pe.edu.uni.sigetur.backend.dto.ConstanciaViajeRequest;
import pe.edu.uni.sigetur.backend.dto.ConstanciaViajeResponse;
import pe.edu.uni.sigetur.backend.service.ConstanciaViajeService;
import pe.edu.uni.sigetur.backend.util.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** API REST de constancias de viaje. */
@RestController
@RequestMapping(path = "api/v1/constancias")
public class ConstanciaViajeController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    ConstanciaViajeService constanciaViajeService;

    /** GET /api/v1/constancias */
    @GetMapping
    public ResponseEntity<?> getConstancias() {
        List<ConstanciaViajeResponse> lista;
        try {
            lista = constanciaViajeService.getConstancias();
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
                    .body(ErrorResponse.builder().message("Lista vacia de Constancias").build());
        }
        return ResponseEntity.ok(lista);
    }

    /** GET /api/v1/constancias/{id} */
    @GetMapping(path = "/{id}")
    public ResponseEntity<?> getConstancia(@PathVariable("id") Long id) {
        ConstanciaViajeResponse response;
        try {
            response = constanciaViajeService.findConstancia(id);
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
                    .body(ErrorResponse.builder().message("No se ubico la Constancia " + id).build());
        }
        return ResponseEntity.ok(response);
    }

    /** POST /api/v1/constancias --- emite constancia de un pago APROBADO. */
    @PostMapping
    public ResponseEntity<?> emitirConstancia(@RequestBody ConstanciaViajeRequest request) {
        logger.info(">insert " + request);
        ConstanciaViajeResponse response;
        try {
            response = constanciaViajeService.emitirConstancia(request);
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
