/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.repository;

import copernic.cat.gestiovehicles.dto.ReservaInformeDto;
import copernic.cat.gestiovehicles.model.EstatReserva;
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
        select r from Reserva r
        where
            (:id is null or r.id = :id)
        and (:email is null or lower(r.client.email) like lower(concat('%', :email, '%')))
        and (:matricula is null or upper(r.vehicle.matricula) like upper(concat('%', :matricula, '%')))
    """)
    List<Reserva> buscarReservesAgent(
            @Param("id") Long id,
            @Param("email") String email,
            @Param("matricula") String matricula
    );

    @Query("""
    select r from Reserva r
    where r.vehicle.matricula = :matricula
      and r.estat = :estat
      and not (r.dataFi < :inici or r.dataInici > :fi)
""")
    List<Reserva> trobarReservesSolapades(
            @Param("matricula") String matricula,
            @Param("inici") LocalDate inici,
            @Param("fi") LocalDate fi,
            @Param("estat") EstatReserva estat
    );

    @Query("""
    select new copernic.cat.gestiovehicles.dto.ReservaInformeDto(
        r.id,
        r.vehicle.matricula,
        r.dataInici,
        r.dataFi,
        r.estat,
        r.preuFinal
    )
    from Reserva r
    where (:dni is null or upper(r.client.dni) = upper(:dni))
    order by r.dataInici desc
""")
    List<ReservaInformeDto> informeReservesPerClient(@Param("dni") String dni);

    @Query("""
    select r from Reserva r
    where
        (:id is null or r.id = :id)
    and (:email is null or lower(r.client.email) like lower(concat('%', :email, '%')))
    and (:matricula is null or upper(r.vehicle.matricula) like upper(concat('%', :matricula, '%')))
""")
    List<Reserva> buscarReservesClient(
            @Param("email") String email,
            @Param("id") Long id,
            @Param("matricula") String matricula
    );

    boolean existsByVehicle_MatriculaIgnoreCaseAndEstat(String matricula, EstatReserva estat);

    void deleteByVehicle_MatriculaIgnoreCase(String matricula);

}
