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

    // Devuelve vehicles disponibles
    public List<Vehicle> vehiclesDisponibles(LocalDate inici, LocalDate fi) {

        List<Vehicle> tots = vehicleRepository.findAll();

        return tots.stream()
                .filter(v -> reservaRepository
                .trobarReservesSolapades(v.getMatricula(), inici, fi)
                .isEmpty())
                .toList();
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

        // COMPROBAR DISPONIBILIDAD 
        boolean ocupat = !reservaRepository
                .trobarReservesSolapades(matricula, inici, fi)
                .isEmpty();

        if (ocupat) {
            throw new RuntimeException("Aquest vehicle ja està reservat en aquestes dates");
        }
        if (!v.isActiu()) {
            throw new IllegalStateException("Aquest vehicle està desactivat");
        }

        Reserva r = new Reserva();
        r.setVehicle(v);
        r.setDataInici(inici);
        r.setDataFi(fi);
        r.setPreuFinal(calcularPreu(matricula, inici, fi));
        r.setEstat(Reserva.EstatReserva.ACTIVA);
        r.setClient(c);

        reservaRepository.save(r);
    }

}
