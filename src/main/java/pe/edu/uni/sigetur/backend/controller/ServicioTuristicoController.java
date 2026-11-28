package pe.edu.uni.sigetur.backend.controller;

import pe.edu.uni.sigetur.backend.dto.ServicioTuristicoRequest;
import pe.edu.uni.sigetur.backend.dto.ServicioTuristicoResponse;
import pe.edu.uni.sigetur.backend.model.enums.CategoriaServicio;
import pe.edu.uni.sigetur.backend.service.ServicioTuristicoService;
import pe.edu.uni.sigetur.backend.util.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** API REST del catalogo de servicios turisticos. */
@RestController
@RequestMapping(path = "api/v1/servicios")
public class ServicioTuristicoController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    ServicioTuristicoService servicioTuristicoService;

    /** GET /api/v1/servicios?categoria=HOSPEDAJE */
    @GetMapping
    public ResponseEntity<?> getServicios(
            @RequestParam(value = "categoria", required = false) CategoriaServicio categoria) {
        List<ServicioTuristicoResponse> lista;
        try {
            lista = servicioTuristicoService.getServicios(categoria);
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
                            .message("Lista vacia de Servicios" + (categoria != null ? " de categoria " + categoria : ""))
                            .build());
        }
        return ResponseEntity.ok(lista);
    }

    /** GET /api/v1/servicios/{id} */
    @GetMapping(path = "/{id}")
    public ResponseEntity<?> getServicio(@PathVariable("id") Long id) {
        ServicioTuristicoResponse response;
        try {
            response = servicioTuristicoService.findServicio(id);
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
                    .body(ErrorResponse.builder().message("No se ubico el Servicio " + id).build());
        }
        return ResponseEntity.ok(response);
    }

    /** POST /api/v1/servicios --- registrar servicio en el catalogo. */
    @PostMapping
    public ResponseEntity<?> insertServicio(@RequestBody ServicioTuristicoRequest request) {
        logger.info(">insert " + request);
        ServicioTuristicoResponse response;
        try {
            response = servicioTuristicoService.insertServicio(request);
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

    /** PUT /api/v1/servicios/{id}/disponibilidad?valor=true|false */
    @PutMapping(path = "/{id}/disponibilidad")
    public ResponseEntity<?> cambiarDisponibilidad(
            @PathVariable("id") Long id,
            @RequestParam("valor") Boolean valor) {
        ServicioTuristicoResponse response;
        try {
            response = servicioTuristicoService.cambiarDisponibilidad(id, valor);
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
                    .body(ErrorResponse.builder().message("No se ubico el Servicio " + id).build());
        }
        return ResponseEntity.ok(response);
    }
}
