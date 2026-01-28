/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package copernic.cat.gestiovehicles.repository;

/**
 *
 * @author orjon
 */
import copernic.cat.gestiovehicles.model.VehicleFoto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VehicleFotoRepository extends JpaRepository<VehicleFoto, Long> {

    Optional<VehicleFoto> findFirstByVehicle_Matricula(String matricula);

    void deleteByVehicle_MatriculaIgnoreCase(String matricula);
}
