package copernic.cat.gestiovehicles.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import copernic.cat.gestiovehicles.model.Vehicle;

public interface VehicleRepository extends JpaRepository<Vehicle, String> {
    // Comprovar si existeix una matricula
    boolean existsByMatricula(String matricula);
    long countByLocalitzacio_CodiPostal(String codiPostal);
}
