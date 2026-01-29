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
import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 *
 * consultar-les, filtrar-les i anul·lar-les segons el rol (client o agent).
 */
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

    /**
     * retorna la llista de vehicles disponibles segons dates i filtres
     * opcionals. es comprova que: - les dates siguin correctes - el vehicle
     * estigui actiu i disponible - no tingui reserves solapades - compleixi els
     * criteris de durada mínima i màxima
     */
    public List<Vehicle> vehiclesDisponibles(LocalDate inici, LocalDate fi, String tipus, String codiPostal) {

        if (inici == null || fi == null) {
            throw new IllegalArgumentException("les dates són obligatòries");
        }

        if (fi.isBefore(inici)) {
            throw new IllegalArgumentException("la data fi no pot ser anterior a la data inici");
        }

        long dies = ChronoUnit.DAYS.between(inici, fi) + 1;

        // Estados que BLOQUEAN disponibilidad:
        List<EstatReserva> estatsQueBloquegen = List.of(
                EstatReserva.ACTIVA,
                EstatReserva.LLIURADA
        );

        return vehicleRepository.findAll().stream()
                .filter(Vehicle::isActiu)
                .filter(Vehicle::isDisponible)
                .filter(v -> v.getMinDiesLloguer() != null && v.getMaxDiesLloguer() != null)
                .filter(v -> dies >= v.getMinDiesLloguer() && dies <= v.getMaxDiesLloguer())
                // bloquea si hay solape con ACTIVA o LLIURADA
                .filter(v -> reservaRepository
                .trobarReservesSolapades(v.getMatricula(), inici, fi, estatsQueBloquegen)
                .isEmpty())
                // filtros opcionales
                .filter(v -> tipus == null || tipus.isBlank()
                || (v.getTipus() != null && v.getTipus().name().equalsIgnoreCase(tipus)))
                .filter(v -> codiPostal == null || codiPostal.isBlank()
                || (v.getLocalitzacio() != null && codiPostal.equals(v.getLocalitzacio().getCodiPostal())))
                .toList();
    }

    /**
     * crea una reserva nova associada a l'usuari autenticat. es valida que: -
     * l'usuari existeixi - el vehicle estigui actiu - no estigui reservat en el
     * rang de dates després es guarda la reserva i també un històric en
     * mongodb.
     */
    public void crearReserva(String matricula, LocalDate inici, LocalDate fi, String emailUsuari) {

        Vehicle v = vehicleRepository.findById(matricula).orElseThrow();

        Usuaris u = usuariRepository.findByEmail(emailUsuari);
        if (u == null) {
            throw new RuntimeException("usuari no trobat");
        }

        if (!v.isActiu()) {
            throw new IllegalStateException("aquest vehicle està desactivat");
        }

        boolean ocupat = !reservaRepository
                .trobarReservesSolapades(
                        matricula,
                        inici,
                        fi,
                        List.of(EstatReserva.ACTIVA, EstatReserva.LLIURADA)
                )
                .isEmpty();

        if (ocupat) {
            throw new RuntimeException("aquest vehicle ja està reservat en aquestes dates");
        }

        Reserva r = new Reserva();
        r.setVehicle(v);
        r.setDataInici(inici);
        r.setDataFi(fi);
        r.setPreuFinal(calcularPreu(matricula, inici, fi));
        r.setEstat(EstatReserva.ACTIVA);
        r.setClient(u);

        Reserva guardada = reservaRepository.save(r);

        // es guarda un registre històric de la reserva a mongodb
        ReservaHistoricDoc doc = new ReservaHistoricDoc();
        doc.setReservaId(guardada.getId());
        doc.setDataInici(guardada.getDataInici());
        doc.setDataFi(guardada.getDataFi());
        doc.setPreuFinal(guardada.getPreuFinal());
        doc.setEstat(guardada.getEstat().name());
        doc.setVehicleMatricula(v.getMatricula());
        doc.setVehicleModel(v.getModel());
        doc.setClientDni(u.getDni());
        doc.setClientNom(u.getNom());
        doc.setClientEmail(u.getEmail());
        doc.setCreatedAt(LocalDateTime.now());

        reservaHistoricMongoRepository.save(doc);
    }

    /**
     * cerca reserves del client autenticat amb filtres opcionals. es normalitza
     * la matrícula perquè la consulta funcioni correctament.
     */
    public List<Reserva> buscarReservesClient(String email, Long id, String matricula) {

        String matriculaFiltrada
                = (matricula == null || matricula.isBlank())
                ? null
                : matricula.trim().toUpperCase();

        return reservaRepository.buscarReservesClient(
                email,
                id,
                matriculaFiltrada
        );
    }

    /**
     * cerca de reserves per part d'un agent. es fa la conversió de camps buits
     * a null per evitar errors a la query jpql.
     */
    public List<Reserva> buscarReservesAgent(Long id, String email, String matricula) {

        String emailFiltrat
                = (email == null || email.isBlank()) ? null : email.trim();

        String matriculaFiltrada
                = (matricula == null || matricula.isBlank())
                ? null
                : matricula.trim().toUpperCase();

        return reservaRepository.buscarReservesAgent(
                id,
                emailFiltrat,
                matriculaFiltrada
        );
    }

    /**
     * anul·lació d'una reserva per part d'un agent. l'agent decideix el
     * percentatge de retorn i el motiu de l'anul·lació.
     */
    @Transactional
    public void anularReservaAgent(Long reservaId, String motiu, Double percentatge) {

        Reserva r = reservaRepository.findById(reservaId).orElseThrow();

        if (r.getEstat() == EstatReserva.CANCELADA) {
            throw new RuntimeException("ja anul·lada");
        }

        BigDecimal percent = BigDecimal.valueOf(percentatge);
        BigDecimal retorn = r.getPreuFinal()
                .multiply(percent)
                .divide(BigDecimal.valueOf(100));

        r.setMotiuCancelacio(motiu);
        r.setPercentatgeRetorn(percent);
        r.setImportRetornat(retorn);
        r.setEstat(EstatReserva.CANCELADA);

        reservaRepository.save(r);
    }

    /**
     * retorna totes les reserves associades a un client.
     */
    public List<Reserva> reservesDelClient(String email) {
        return reservaRepository.findByClient_EmailIgnoreCase(email);
    }

    // nombre de dies mínims per retornar el 100% de l'import
    @Value("${reserva.cancelacio.dies}")
    private int diesCancelacio;

    /**
     * anul·lació d'una reserva per part del client. si s'anul·la amb suficient
     * antelació es retorna el 100%, en cas contrari no es retorna cap import.
     */
    @Transactional
    public void anularReservaClient(Long reservaId, String email) {

        Reserva r = reservaRepository
                .findByIdAndClient_EmailIgnoreCase(reservaId, email)
                .orElseThrow(() -> new RuntimeException("reserva no trobada"));

        if (r.getEstat() == EstatReserva.CANCELADA) {
            throw new RuntimeException("ja està anul·lada");
        }

        long diesAntelacio = ChronoUnit.DAYS.between(
                LocalDate.now(),
                r.getDataInici()
        );

        BigDecimal retorn;

        if (diesAntelacio >= diesCancelacio) {
            retorn = r.getPreuFinal();
            r.setPercentatgeRetorn(BigDecimal.valueOf(100));
        } else {
            retorn = BigDecimal.ZERO;
            r.setPercentatgeRetorn(BigDecimal.ZERO);
        }

        r.setImportRetornat(retorn);
        r.setMotiuCancelacio("anul·lació sol·licitada pel client");
        r.setEstat(EstatReserva.CANCELADA);

        reservaRepository.save(r);
    }

    /**
     * càlcul del preu total d'una reserva segons el nombre de dies.
     */
    public BigDecimal calcularPreu(String matricula, LocalDate inici, LocalDate fi) {

        Vehicle v = vehicleRepository.findById(matricula)
                .orElseThrow(() -> new IllegalArgumentException("vehicle no trobat"));

        if (v.getPreuDia() == null) {
            throw new IllegalStateException("el vehicle no té preu per dia");
        }

        long dies = ChronoUnit.DAYS.between(inici, fi);
        if (dies <= 0) {
            dies = 1;
        }

        return v.getPreuDia()
                .multiply(BigDecimal.valueOf(dies))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * retorna una reserva cancel·lada del client per mostrar la notificació.
     */
    public Reserva reservaCanceladaDelClient(Long id, String email) {

        Reserva r = reservaRepository
                .findByIdAndClient_EmailIgnoreCase(id, email)
                .orElseThrow(() -> new RuntimeException("reserva no trobada"));

        if (r.getEstat() != EstatReserva.CANCELADA) {
            throw new RuntimeException("aquesta reserva no està anul·lada");
        }

        return r;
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
        if (r.getFotosLliuramentIds() == null) {
            r.setFotosLliuramentIds(new ArrayList<>());
        }
        r.getFotosLliuramentIds().addAll(ids);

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
        ReservaHistoricDoc doc = new ReservaHistoricDoc();

        doc.setReservaId(r.getId());
        doc.setDataInici(r.getDataInici());
        doc.setDataFi(r.getDataFi());

        doc.setEstat(r.getEstat().name());

        doc.setVehicleMatricula(r.getVehicle().getMatricula());
        doc.setVehicleModel(r.getVehicle().getModel());

        doc.setClientDni(r.getClient().getDni());
        doc.setClientNom(r.getClient().getNom());
        doc.setClientEmail(r.getClient().getEmail());

        doc.setCreatedAt(LocalDateTime.now());
        if (!reservaHistoricMongoRepository.existsByReservaId(r.getId())) {
            reservaHistoricMongoRepository.save(doc);
        }
        reservaHistoricMongoRepository.save(doc);
    }

}
