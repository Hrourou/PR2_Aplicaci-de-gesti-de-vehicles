/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;

import copernic.cat.gestiovehicles.dto.LliuramentReservaDto;
import copernic.cat.gestiovehicles.dto.RetornReservaDto;
import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.EstatReserva;
import copernic.cat.gestiovehicles.model.Incidencia;
import copernic.cat.gestiovehicles.model.Reserva;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.mongo.ReservaHistoricDoc;
import copernic.cat.gestiovehicles.mongo.ReservaHistoricMongoRepository;
import copernic.cat.gestiovehicles.repository.AgentRepository;
import copernic.cat.gestiovehicles.repository.IncidenciaRepository;
import copernic.cat.gestiovehicles.repository.ReservaRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import copernic.cat.gestiovehicles.repository.ClientRepository;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.math.RoundingMode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final VehicleRepository vehicleRepository;
    private final ClientRepository clientRepository;
    private final UsuariRepository usuariRepository;
    private final LliuramentFotoService lliuramentFotoService;

    private final IncidenciaRepository incidenciaRepository;
    private final AgentRepository agentRepository;

    private final ReservaHistoricMongoRepository reservaHistoricMongoRepository;

    public ReservaService(
            ReservaRepository reservaRepository,
            VehicleRepository vehicleRepository,
            ClientRepository clientRepository,
            UsuariRepository usuariRepository,
            LliuramentFotoService lliuramentFotoService,
            IncidenciaRepository incidenciaRepository,
            AgentRepository agentRepository,
            ReservaHistoricMongoRepository reservaHistoricMongoRepository
    ) {
        this.reservaRepository = reservaRepository;
        this.vehicleRepository = vehicleRepository;
        this.clientRepository = clientRepository;
        this.usuariRepository = usuariRepository;
        this.lliuramentFotoService = lliuramentFotoService;
        this.incidenciaRepository = incidenciaRepository;
        this.agentRepository = agentRepository;
        this.reservaHistoricMongoRepository = reservaHistoricMongoRepository;
    }

    public List<Vehicle> vehiclesDisponibles(LocalDate inici, LocalDate fi, String tipus, String codiPostal) {
        if (inici == null || fi == null) {
            throw new IllegalArgumentException("Les dates són obligatòries");
        }
        if (fi.isBefore(inici)) {
            throw new IllegalArgumentException("La data fi no pot ser anterior a la data inici");
        }

        long dies = ChronoUnit.DAYS.between(inici, fi) + 1;

        return vehicleRepository.findAll().stream()
                .filter(Vehicle::isActiu)
                .filter(Vehicle::isDisponible)
                .filter(v -> v.getMinDiesLloguer() != null && v.getMaxDiesLloguer() != null)
                .filter(v -> dies >= v.getMinDiesLloguer() && dies <= v.getMaxDiesLloguer())
                .filter(v -> reservaRepository
                .trobarReservesSolapades(v.getMatricula(), inici, fi,EstatReserva.ACTIVA)
                .isEmpty())
                .filter(v -> tipus == null || tipus.isBlank()
                || (v.getTipus() != null && v.getTipus().name().equalsIgnoreCase(tipus)))
                .filter(v -> codiPostal == null || codiPostal.isBlank()
                || (v.getLocalitzacio() != null && codiPostal.equals(v.getLocalitzacio().getCodiPostal())))
                .toList();
    }

    public void crearReserva(String matricula, LocalDate inici, LocalDate fi, String emailUsuari) {

        Vehicle v = vehicleRepository.findById(matricula).orElseThrow();

        Usuaris u = usuariRepository.findByEmail(emailUsuari);
        if (u == null) {
            throw new RuntimeException("Usuari no trobat");
        }

        if (!v.isActiu()) {
            throw new IllegalStateException("Aquest vehicle està desactivat");
        }

        boolean ocupat = !reservaRepository
                .trobarReservesSolapades(matricula, inici, fi,EstatReserva.ACTIVA)
                .isEmpty();

        if (ocupat) {
            throw new RuntimeException("Aquest vehicle ja està reservat en aquestes dates");
        }

        Reserva r = new Reserva();
        r.setVehicle(v);
        r.setDataInici(inici);
        r.setDataFi(fi);
        r.setPreuFinal(calcularPreu(matricula, inici, fi));
        r.setEstat(EstatReserva.ACTIVA);
        r.setClient(u);

        Reserva guardada = reservaRepository.save(r);

        // Histórico Mongo
        ReservaHistoricDoc doc = new ReservaHistoricDoc();
        doc.setReservaId(guardada.getId());
        doc.setDataInici(guardada.getDataInici());
        doc.setDataFi(guardada.getDataFi());
        doc.setPreuFinal(guardada.getPreuFinal());
        doc.setEstat(guardada.getEstat() != null ? guardada.getEstat().name() : null);

        doc.setVehicleMatricula(v.getMatricula());
        doc.setVehicleModel(v.getModel());

        doc.setClientDni(u.getDni());
        doc.setClientNom(u.getNom());
        doc.setClientEmail(u.getEmail());

        doc.setCreatedAt(LocalDateTime.now());

        reservaHistoricMongoRepository.save(doc);
    }

    public List<Reserva> buscarReservesAgent(Long id, String email, String matricula) {
        return reservaRepository.buscarReservesAgent(
                id,
                (email == null || email.isBlank()) ? null : email.trim(),
                (matricula == null || matricula.isBlank()) ? null : matricula.trim().toUpperCase()
        );
    }

    @Transactional
    public void anularReservaAgent(Long reservaId, String motiu, Double percentatgeRetorn) {
        Reserva r = reservaRepository.findById(reservaId).orElseThrow();

        if (r.getEstat() == EstatReserva.CANCELADA) {
            throw new RuntimeException("Aquesta reserva ja està anul·lada");
        }

        r.setMotiuCancelacio(motiu);

        r.setPercentatgeRetorn(
                percentatgeRetorn == null ? null : BigDecimal.valueOf(percentatgeRetorn)
        );
        r.setEstat(EstatReserva.CANCELADA);

        reservaRepository.save(r);
    }

    public List<Reserva> reservesDelClient(String email) {
        return reservaRepository.findByClient_EmailIgnoreCase(email);
    }

    public void anularReserva(Long reservaId, String email) {

        Reserva r = reservaRepository
                .findByIdAndClient_EmailIgnoreCase(reservaId, email)
                .orElseThrow(() -> new RuntimeException("Reserva no trobada o no autoritzada"));

        if (r.getEstat() == EstatReserva.CANCELADA) {
            throw new RuntimeException("Aquesta reserva ja està anul·lada");
        }

        r.setEstat(EstatReserva.CANCELADA);
        reservaRepository.save(r);
    }

    // ===== LLIURAR =====
    @Transactional
    public void lliurarReserva(Long reservaId, @Valid LliuramentReservaDto dto, MultipartFile[] fotos) {

        Reserva r = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no trobada"));

        if (r.getEstat() != EstatReserva.ACTIVA) {
            throw new IllegalStateException("Només es pot lliurar una reserva ACTIVA");
        }

        LocalDateTime dataHora = (dto.getDataHora() != null) ? dto.getDataHora() : LocalDateTime.now();

        r.setDataHoraLliurament(dataHora);
        r.setEstatLliuramentDescripcio(dto.getDescripcio());
        r.setEstat(EstatReserva.LLIURADA);

        List<String> ids = new ArrayList<>();
        if (fotos != null) {
            for (MultipartFile f : fotos) {
                if (f != null && !f.isEmpty()) {
                    ids.add(lliuramentFotoService.guardarFoto(f));
                }
            }
        }
        if (r.getFotosLliuramentIds() != null) {
            r.getFotosLliuramentIds().addAll(ids);
        }

        reservaRepository.save(r);
    }

    // ===== RETORNAR =====
    @Transactional
    public void retornarReserva(Long reservaId, RetornReservaDto dto) {

        Reserva r = reservaRepository.findById(reservaId).orElseThrow();

        if (r.getEstat() != EstatReserva.LLIURADA) {
            throw new IllegalStateException("Només es pot retornar una reserva en estat LLIURADA");
        }

        Vehicle v = r.getVehicle();

        LocalDateTime retorn = dto.getDataHoraRetorn() != null ? dto.getDataHoraRetorn() : LocalDateTime.now();
        r.setDataHoraRetorn(retorn);

        LocalDateTime fiTeorica;
        if (r.getDataHoraLliurament() != null) {
            fiTeorica = r.getDataFi().atTime(r.getDataHoraLliurament().toLocalTime());
        } else {
            fiTeorica = r.getDataFi().atTime(0, 0);
        }

        long minuts = ChronoUnit.MINUTES.between(fiTeorica, retorn);
        int horesRetard = (minuts > 0) ? (int) ((minuts + 59) / 60) : 0;
        r.setHoresRetard(horesRetard);

        BigDecimal preuDia = v.getPreuDia();
        BigDecimal preuHora = preuDia.divide(BigDecimal.valueOf(24), 2, RoundingMode.HALF_UP);
        BigDecimal costRetard = preuHora.multiply(BigDecimal.valueOf(horesRetard)).setScale(2, RoundingMode.HALF_UP);

        BigDecimal fiansa = v.getFiansaStandard().setScale(2, RoundingMode.HALF_UP);
        BigDecimal retengut = costRetard;

        if (dto.isTeDesperfectes()) {
            Agent agent = agentRepository.findByEmail("agent@test.com").orElseThrow();

            Incidencia inc = new Incidencia();
            inc.setVehicle(v);
            inc.setAgent(agent);
            inc.setDescripcio(dto.getDescripcioDesperfectes());
            inc.setDataInici(LocalDateTime.now());
            inc.setImputableClient(dto.isImputableClient());
            inc.setReserva(r);

            incidenciaRepository.save(inc);

            if (dto.isImputableClient()) {
                retengut = fiansa;
            }
        }

        if (retengut.compareTo(fiansa) > 0) {
            retengut = fiansa;
        }
        BigDecimal retornat = fiansa.subtract(retengut).max(BigDecimal.ZERO);

        r.setImportRetengut(retengut);
        r.setImportRetornat(retornat);

        r.setEstat(EstatReserva.RETORNADA);
        reservaRepository.save(r);
    }

    public BigDecimal calcularPreu(String matricula, LocalDate inici, LocalDate fi) {
        Vehicle v = vehicleRepository.findById(matricula)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle no trobat"));

        if (v.getPreuDia() == null) {
            throw new IllegalStateException("El vehicle no té preu per dia");
        }

        long dies = ChronoUnit.DAYS.between(inici, fi);
        if (dies <= 0) {
            dies = 1;
        }

        return v.getPreuDia()
                .multiply(BigDecimal.valueOf(dies))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
