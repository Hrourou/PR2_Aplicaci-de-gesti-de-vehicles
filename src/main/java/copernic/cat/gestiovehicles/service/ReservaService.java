/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;

import copernic.cat.gestiovehicles.model.Client;
import copernic.cat.gestiovehicles.model.Reserva;
import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.repository.ReservaRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import copernic.cat.gestiovehicles.repository.ClientRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final VehicleRepository vehicleRepository;
    private final ClientRepository clientRepository;

    public ReservaService(
            ReservaRepository reservaRepository,
            VehicleRepository vehicleRepository,
            ClientRepository clientRepository
    ) {
        this.reservaRepository = reservaRepository;
        this.vehicleRepository = vehicleRepository;
        this.clientRepository = clientRepository;
    }

    // Devuelve vehicles disponibles + filtros
    public List<Vehicle> vehiclesDisponibles(
            LocalDate inici,
            LocalDate fi,
            String tipus,
            String codiPostal
    ) {

        List<Vehicle> disponibles = vehicleRepository.findAll().stream()
                // NO mostrar vehicles desactivats
                .filter(Vehicle::isActiu)
                // () si també vols que només surtin els "disponible=true"
                .filter(Vehicle::isDisponible)

                // només els que NO tenen reserves solapades
                .filter(v -> reservaRepository
                .trobarReservesSolapades(v.getMatricula(), inici, fi)
                .isEmpty())
                .toList();

        if (tipus != null && !tipus.isBlank()) {
            disponibles = disponibles.stream()
                    .filter(v -> v.getTipus().name().equals(tipus))
                    .toList();
        }

        if (codiPostal != null && !codiPostal.isBlank()) {
            disponibles = disponibles.stream()
                    .filter(v -> v.getLocalitzacio() != null
                    && v.getLocalitzacio().getCodiPostal().equals(codiPostal))
                    .toList();
        }

        return disponibles;
    }

    // Calcular precio de reserva
    public double calcularPreu(String matricula, LocalDate inici, LocalDate fi) {
        Vehicle v = vehicleRepository.findById(matricula).orElseThrow();
        long dies = ChronoUnit.DAYS.between(inici, fi) + 1;
        return dies * v.getPreuDia().doubleValue();
    }

    public void crearReserva(String matricula, LocalDate inici, LocalDate fi) {

        Vehicle v = vehicleRepository.findById(matricula).orElseThrow();
        Client c = clientRepository.findByEmail("client@test.com");

        if (!v.isActiu()) {
            throw new IllegalStateException("Aquest vehicle està desactivat");
        }

        boolean ocupat = !reservaRepository
                .trobarReservesSolapades(matricula, inici, fi)
                .isEmpty();

        if (ocupat) {
            throw new RuntimeException("Aquest vehicle ja està reservat en aquestes dates");
        }

        Reserva r = new Reserva();
        r.setVehicle(v);
        r.setDataInici(inici);
        r.setDataFi(fi);
        r.setPreuFinal(calcularPreu(matricula, inici, fi));
        r.setEstat(Reserva.EstatReserva.ACTIVA);
        r.setClient(c);

        reservaRepository.save(r);

        //YA NO DISPONIBLE
        v.setDisponible(false);
        vehicleRepository.save(v);
    }

    public List<Reserva> reservesDelClient(String email) {
        return reservaRepository.findByClientEmail(email);
    }

    public void anularReserva(Long reservaId, String email) {

        Reserva r = reservaRepository
                .findByIdAndClientEmail(reservaId, email)
                .orElseThrow(() -> new RuntimeException("Reserva no trobada o no autoritzada"));

        if (r.getEstat() == Reserva.EstatReserva.CANCELADA) {
            throw new RuntimeException("Aquesta reserva ja està anul·lada");
        }

        r.setEstat(Reserva.EstatReserva.CANCELADA);
        reservaRepository.save(r);
    }
    // per agent
    public List<Reserva> buscarReservesAgent(
        Long id,
        String email,
        String matricula
) {
    return reservaRepository.buscarReservesAgent(
            id,
            (email == null || email.isBlank()) ? null : email,
            (matricula == null || matricula.isBlank()) ? null : matricula
    );
}

public void anularReservaAgent(
        Long id,
        String motiu,
        Double percentatgeRetorn
) {
    Reserva r = reservaRepository.findById(id).orElseThrow();
    r.setEstat(Reserva.EstatReserva.CANCELADA);

    // 
    // r.setMotiuAnulacio(motiu);
    // r.setPercentatgeRetorn(percentatgeRetorn);

    reservaRepository.save(r);
}




}
