package pe.edu.uni.sigetur.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.uni.sigetur.backend.model.Observacion;

import java.util.List;

public interface ObservacionRepository extends JpaRepository<Observacion, Long> {

    List<Observacion> findByCotizacionIdCotizacionOrderByFechaRegistroDesc(Long idCotizacion);

    boolean existsByCotizacionIdCotizacion(Long idCotizacion);
}
