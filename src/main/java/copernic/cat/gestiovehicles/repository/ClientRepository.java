/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package copernic.cat.gestiovehicles.repository;

import copernic.cat.gestiovehicles.model.Client;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author orjon
 */
public interface ClientRepository extends JpaRepository<Client, String> {

    Optional<Client> findByEmailIgnoreCase(String email);

    Client findByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);
}
