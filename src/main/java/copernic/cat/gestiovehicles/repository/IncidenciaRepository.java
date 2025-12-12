/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import copernic.cat.gestiovehicles.model.Incidencia;

/**
 *
 * @author Achraf
 */


public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
    // JpaRepository ja ens dóna save(), findById(), deleteById(), etc.
}