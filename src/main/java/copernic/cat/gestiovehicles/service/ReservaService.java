/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;

import copernic.cat.gestiovehicles.dto.LliuramentReservaDto;
import copernic.cat.gestiovehicles.dto.RetornReservaDto;
import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.Client;
import copernic.cat.gestiovehicles.model.Incidencia;
import copernic.cat.gestiovehicles.model.Reserva;
import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.repository.AgentRepository;
import copernic.cat.gestiovehicles.repository.ReservaRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import copernic.cat.gestiovehicles.repository.ClientRepository;
import copernic.cat.gestiovehicles.repository.IncidenciaRepository;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.math.RoundingMode;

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
    private final IncidenciaRepository incidenciaRepository;
    private final AgentRepository agentRepository;

    public ReservaService(
            ReservaRepository reservaRepository,
            VehicleRepository vehicleRepository,
            ClientRepository clientRepository,
            LliuramentFotoService lliuramentFotoService,
            IncidenciaRepository incidenciaRepository,
            AgentRepository agentRepository
    ) {
        this.reservaRepository = reservaRepository;
        this.vehicleRepository = vehicleRepository;
        this.clientRepository = clientRepository;
        this.lliuramentFotoService = lliuramentFotoService;
        this.incidenciaRepository = incidenciaRepository;
        this.agentRepository = agentRepository;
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

    @Transactional
    public void retornarReserva(Long reservaId, RetornReservaDto dto) {

        Reserva r = reservaRepository.findById(reservaId).orElseThrow();

        if (r.getEstat() != Reserva.EstatReserva.LLIURADA) {
            throw new IllegalStateException("Només es pot retornar una reserva en estat LLIURADA");
        }

        Vehicle v = r.getVehicle();

        LocalDateTime retorn = dto.getDataHoraRetorn();
        r.setDataHoraRetorn(retorn);

        // 1) calcular retraso
        // Si tienes dataHoraLliurament, úsala para formar la hora teórica final.
        // Si NO la tienes, asumimos fin a las 00:00 del día dataFi (menos preciso).
        LocalDateTime fiTeorica;

        if (r.getDataHoraLliurament() != null) {
            fiTeorica = r.getDataFi().atTime(r.getDataHoraLliurament().toLocalTime());
        } else {
            // fallback si por lo que sea no hay dataHoraLliurament
            fiTeorica = r.getDataFi().atTime(0, 0);
        }

        long minuts = ChronoUnit.MINUTES.between(fiTeorica, retorn);
        int horesRetard = 0;

        if (minuts > 0) {
            horesRetard = (int) ((minuts + 59) / 60); // ceil
        }
        r.setHoresRetard(horesRetard);

        // 2) coste por hora = preuDia / 24
        BigDecimal preuDia = v.getPreuDia(); // BigDecimal
        BigDecimal preuHora = preuDia.divide(BigDecimal.valueOf(24), 2, RoundingMode.HALF_UP);

        BigDecimal costRetard = preuHora.multiply(BigDecimal.valueOf(horesRetard)).setScale(2, RoundingMode.HALF_UP);

        // 3) aplicar fiança
        BigDecimal fiansa = v.getFiansaStandard().setScale(2, RoundingMode.HALF_UP);

        BigDecimal retengut = BigDecimal.ZERO;

        // si hay retraso, se retiene del depósito
        retengut = retengut.add(costRetard);

        // 4) si hay desperfectos => crear incidencia y decidir fianza
        if (dto.isTeDesperfectes()) {
            // Aquí hay que conseguir el Agent.
            // Opción rápida (demo): agent fijo
            Agent agent = agentRepository.findByEmail("agent@test.com").orElseThrow();

            Incidencia inc = new Incidencia();
            inc.setVehicle(v);
            inc.setAgent(agent);
            inc.setDescripcio(dto.getDescripcioDesperfectes());
            inc.setDataInici(LocalDateTime.now());
            inc.setImputableClient(dto.isImputableClient());
            inc.setReserva(r); // si añadiste relación

            incidenciaRepository.save(inc);

            if (dto.isImputableClient()) {
                // retener toda la fianza (como dice el enunciado)
                retengut = fiansa;
            }
        }

        // 5) calcular importes anotados (no paga el sistema, solo lo registra)
        if (retengut.compareTo(fiansa) > 0) {
            retengut = fiansa; // nunca más de la fianza
        }
        BigDecimal retornat = fiansa.subtract(retengut).max(BigDecimal.ZERO);

        r.setImportRetengut(retengut);
        r.setImportRetornat(retornat);

        // 6) cerrar reserva
        r.setEstat(Reserva.EstatReserva.RETORNADA);

        // 7) marcar vehículo disponible otra vez
        v.setDisponible(true);

        reservaRepository.save(r);
        vehicleRepository.save(v);
    }
}
