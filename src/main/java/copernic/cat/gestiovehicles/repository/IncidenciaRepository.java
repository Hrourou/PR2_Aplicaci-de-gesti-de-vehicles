package copernic.cat.gestiovehicles.repository;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.model.Incidencia;
import copernic.cat.gestiovehicles.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
    List<Incidencia> findByVehicleOrderByCreatedAtDesc(Vehicle vehicle);
}


