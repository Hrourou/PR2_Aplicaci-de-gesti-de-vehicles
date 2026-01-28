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
   WHERE (:matricula IS NULL OR UPPER(i.vehicle.matricula) = UPPER(:matricula))
     AND (:codiPostal IS NULL OR i.localitzacio.codiPostal = :codiPostal)
     AND (:dniClient IS NULL OR i.client.dni = :dniClient)
     AND (:estat IS NULL OR i.estat = :estat)
   ORDER BY i.dataInici DESC
""")
    List<Incidencia> filtrar(
            @Param("matricula") String matricula,
            @Param("codiPostal") String codiPostal,
            @Param("dniClient") String dniClient,
            @Param("estat") EstatIncidencia estat
    );

    List<Incidencia> findAllByOrderByDataIniciDesc();

    List<Incidencia> findByVehicle_MatriculaIgnoreCaseOrderByDataIniciDesc(String matricula);

    boolean existsByVehicle_MatriculaAndEstat(String matricula, EstatIncidencia estat);

    List<Incidencia> findByVehicle_MatriculaIgnoreCaseAndEstat(String matricula, EstatIncidencia estat);

    void deleteByVehicle_MatriculaIgnoreCase(String matricula);

}
