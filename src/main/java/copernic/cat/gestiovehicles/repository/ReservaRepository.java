/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.repository;

import copernic.cat.gestiovehicles.model.Reserva;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 *
 * @author HAMZA
 */
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByClient_EmailIgnoreCase(String email);

    Optional<Reserva> findByIdAndClient_EmailIgnoreCase(Long id, String email);

    List<Reserva> findByVehicle_MatriculaIgnoreCase(String matricula);

    @Query("""
    SELECT r FROM Reserva r
    WHERE (:id IS NULL OR r.id = :id)
      AND (:email IS NULL OR r.client.email LIKE %:email%)
      AND (:matricula IS NULL OR r.vehicle.matricula LIKE %:matricula%)
      AND r.estat = 'ACTIVA'
""")
    List<Reserva> buscarReservesAgent(
            @Param("id") Long id,
            @Param("email") String email,
            @Param("matricula") String matricula
    );

    @Query("""
        SELECT r FROM Reserva r
        WHERE r.vehicle.matricula = :matricula
        AND r.estat = 'ACTIVA'
        AND r.dataInici <= :dataFi
        AND r.dataFi >= :dataInici
    """)
    List<Reserva> trobarReservesSolapades(
            @Param("matricula") String matricula,
            @Param("dataInici") LocalDate dataInici,
            @Param("dataFi") LocalDate dataFi
    );
}
