/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package copernic.cat.gestiovehicles.repository;

import copernic.cat.gestiovehicles.model.Client;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 *
 * @author orjon
 */
public interface ClientRepository extends JpaRepository<Client, String> {

    Optional<Client> findByEmailIgnoreCase(String email);

    Client findByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<Client> findAllByOrderByNomAsc();

    @Query("""
    select c from Client c
    where
        (:nacionalitat is null or :nacionalitat = '' or lower(c.nacionalitat) like lower(concat('%', :nacionalitat, '%')))
    and (:cognom is null or :cognom = '' or lower(c.cognoms) like lower(concat('%', :cognom, '%')))
    and (:telefon is null or :telefon = '' or c.telefon like concat('%', :telefon, '%'))
    """)
    List<Client> filtrar(
            @Param("nacionalitat") String nacionalitat,
            @Param("cognom") String cognom,
            @Param("telefon") String telefon
    );
}
