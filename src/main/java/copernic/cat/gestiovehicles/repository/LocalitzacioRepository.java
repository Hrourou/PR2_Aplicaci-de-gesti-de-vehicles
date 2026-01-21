/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package copernic.cat.gestiovehicles.repository;
import copernic.cat.gestiovehicles.model.Localitzacio;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 *
 * @author orjon
 */


public interface LocalitzacioRepository extends JpaRepository<Localitzacio, String> {
    boolean existsByCodiPostal(String codiPostal);
    
    boolean existsByAgentAssignat_Dni(String dni);

    Optional<Localitzacio> findByAgentAssignat_Dni(String dni);
}
