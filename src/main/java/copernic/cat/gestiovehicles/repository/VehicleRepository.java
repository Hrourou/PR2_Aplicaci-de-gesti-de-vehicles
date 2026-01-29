package copernic.cat.gestiovehicles.repository;

import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.model.TipusVehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import copernic.cat.gestiovehicles.model.Vehicle;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VehicleRepository extends JpaRepository<Vehicle, String> {

    // Comprovar si existeix una matricula
    boolean existsByMatricula(String matricula);

    long countByLocalitzacio_CodiPostal(String codiPostal);

    List<Vehicle> findByActiuTrue();

    List<Vehicle> findByLocalitzacio(Localitzacio localitzacio);

    @Query("""
    select v from Vehicle v
    where v.actiu = true
      and v.disponible = true
      and :dies between v.minDiesLloguer and v.maxDiesLloguer
      and (:tipus is null or :tipus = '' or v.tipus = :tipusEnum)
      and (:codiPostal is null or :codiPostal = '' or v.localitzacio.codiPostal = :codiPostal)
      and not exists (
          select 1 from Reserva r
          where r.vehicle = v
            and r.estat in (copernic.cat.gestiovehicles.model.EstatReserva.ACTIVA,
                                 copernic.cat.gestiovehicles.model.EstatReserva.LLIURADA)
            and not (r.dataFi < :inici or r.dataInici > :fi)
      )
""")
    List<Vehicle> findVehiclesDisponiblesFiltrats(
            @Param("inici") LocalDate inici,
            @Param("fi") LocalDate fi,
            @Param("dies") long dies,
            @Param("tipus") String tipus,
            @Param("tipusEnum") TipusVehicle tipusEnum,
            @Param("codiPostal") String codiPostal
    );
}
