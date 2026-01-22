package copernic.cat.gestiovehicles.repository;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.model.Incidencia;
import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.model.EstatIncidencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
    List<Incidencia> findByVehicleOrderByCreatedAtDesc(Vehicle vehicle);

    @Query("""
        SELECT i FROM Incidencia i
        WHERE (:matricula IS NULL OR i.vehicle.matricula = :matricula)
          AND (:localitzacio IS NULL OR i.localitzacio.codiPostal = :localitzacio)
          AND (:dniClient IS NULL OR i.client.dni = :dniClient)
          AND (:estat IS NULL OR i.estat = :estat)
        ORDER BY i.dataInici DESC
        """)
    List<Incidencia> filtrar(
        @Param("matricula") String matricula,
        @Param("localitzacio") String localitzacioCodiPostal,
        @Param("dniClient") String dniClient,
        @Param("estat") EstatIncidencia estat
    );
}



