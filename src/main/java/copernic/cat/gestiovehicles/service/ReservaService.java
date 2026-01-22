/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;

import copernic.cat.gestiovehicles.dto.LliuramentReservaDto;
import copernic.cat.gestiovehicles.model.Client;
import copernic.cat.gestiovehicles.model.Reserva;
import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.repository.ReservaRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import copernic.cat.gestiovehicles.repository.ClientRepository;
import jakarta.validation.Valid;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final VehicleRepository vehicleRepository;
    private final ClientRepository clientRepository;
    private final LliuramentFotoService lliuramentFotoService;
    
    public ReservaService(
            ReservaRepository reservaRepository,
            VehicleRepository vehicleRepository,
            ClientRepository clientRepository,
            LliuramentFotoService lliuramentFotoService
    ) {
        this.reservaRepository = reservaRepository;
        this.vehicleRepository = vehicleRepository;
        this.clientRepository = clientRepository;
        this.lliuramentFotoService = lliuramentFotoService;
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
        return reservaRepository.findByClient_EmailIgnoreCase(email);
    }

    public void anularReserva(Long reservaId, String email) {

        Reserva r = reservaRepository
                .findByIdAndClient_EmailIgnoreCase(reservaId, email)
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
    
    @Transactional
    public void lliurarReserva(Long reservaId, @Valid LliuramentReservaDto dto, MultipartFile[] fotos) {

        Reserva r = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no trobada"));

        if (r.getEstat() != Reserva.EstatReserva.ACTIVA) {
            throw new IllegalStateException("Només es pot lliurar una reserva ACTIVA");
        }

        // Si no te pasan fecha/hora, usamos ahora
        LocalDateTime dataHora = (dto.getDataHora() != null) ? dto.getDataHora() : LocalDateTime.now();

        r.setDataHoraLliurament(dataHora);
        r.setEstatLliuramentDescripcio(dto.getDescripcio());
        r.setEstat(Reserva.EstatReserva.LLIURADA);

        // Fotos opcionales
        List<String> ids = new ArrayList<>();
        if (fotos != null) {
            for (MultipartFile f : fotos) {
                if (f != null && !f.isEmpty()) {
                    ids.add(lliuramentFotoService.guardarFoto(f));
                }
            }
        }
        r.getFotosLliuramentIds().addAll(ids);

        reservaRepository.save(r);
    }
}

