package pe.edu.uni.sigetur.backend.controller;

import pe.edu.uni.sigetur.backend.dto.SolicitudPaqueteRequest;
import pe.edu.uni.sigetur.backend.dto.SolicitudPaqueteResponse;
import pe.edu.uni.sigetur.backend.model.enums.EstadoSolicitud;
import pe.edu.uni.sigetur.backend.service.SolicitudPaqueteService;
import pe.edu.uni.sigetur.backend.util.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** API REST de solicitudes de paquete (CUS01 y CUS02). */
@RestController
@RequestMapping(path = "api/v1/solicitudes")
public class SolicitudPaqueteController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    SolicitudPaqueteService solicitudPaqueteService;

    /** GET /api/v1/solicitudes?estado=REGISTRADA */
    @GetMapping
    public ResponseEntity<?> getSolicitudes(
            @RequestParam(value = "estado", required = false) EstadoSolicitud estado) {
        List<SolicitudPaqueteResponse> lista;
        try {
            lista = solicitudPaqueteService.getSolicitudes(estado);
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
                            .message("Lista vacia de Solicitudes" + (estado != null ? " con estado " + estado : ""))
                            .build());
        }
        return ResponseEntity.ok(lista);
    }

    /** GET /api/v1/solicitudes/{id} */
    @GetMapping(path = "/{id}")
    public ResponseEntity<?> getSolicitud(@PathVariable("id") Long id) {
        SolicitudPaqueteResponse response;
        try {
            response = solicitudPaqueteService.findSolicitud(id);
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
                    .body(ErrorResponse.builder().message("No se ubico la Solicitud " + id).build());
        }
        return ResponseEntity.ok(response);
    }

    /** POST /api/v1/solicitudes --- CUS01: registrar solicitud. */
    @PostMapping
    public ResponseEntity<?> insertSolicitud(@RequestBody SolicitudPaqueteRequest request) {
        logger.info(">insert " + request);
        SolicitudPaqueteResponse response;
        try {
            response = solicitudPaqueteService.insertSolicitud(request);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        } catch (Exception e) {
            logger.error("Error Inesperado", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        }
        return ResponseEntity.ok(response);
    }

    /** PUT /api/v1/solicitudes/{id}/atender --- CUS02: el agente atiende la solicitud. */
    @PutMapping(path = "/{id}/atender")
    public ResponseEntity<?> atenderSolicitud(@PathVariable("id") Long id) {
        SolicitudPaqueteResponse response;
        try {
            response = solicitudPaqueteService.atenderSolicitud(id);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        } catch (Exception e) {
            logger.error("Error Inesperado", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ErrorResponse.builder().message(e.getMessage()).build());
        }
        if (response == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ErrorResponse.builder().message("No se ubico la Solicitud " + id).build());
        }
        return ResponseEntity.ok(response);
    }
}
