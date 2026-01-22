package copernic.cat.gestiovehicles.repository;

import copernic.cat.gestiovehicles.model.Localitzacio;
import org.springframework.data.jpa.repository.JpaRepository;
import copernic.cat.gestiovehicles.model.Vehicle;
import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, String> {

    // Comprovar si existeix una matricula
    boolean existsByMatricula(String matricula);

    long countByLocalitzacio_CodiPostal(String codiPostal);

    List<Vehicle> findByActiuTrue();
    
    List<Vehicle> findByLocalitzacio(Localitzacio localitzacio);

}
