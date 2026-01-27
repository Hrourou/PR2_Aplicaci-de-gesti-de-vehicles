/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.repository;

import copernic.cat.gestiovehicles.model.Agent;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author HAMZA
 */
public interface AgentRepository extends JpaRepository<Agent, String> {

    Optional<Agent> findByEmail(String email);

    Optional<Agent> findByDni(String dni);    

    List<Agent> findByLocalitzacioIsNull();

    boolean existsByLocalitzacio_CodiPostal(String codiPostal);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndDniNot(String email, String dni);


}
    