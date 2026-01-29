package copernic.cat.gestiovehicles.service;

/**
 *
 * @author bharr
 */
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import copernic.cat.gestiovehicles.model.Agent;

import copernic.cat.gestiovehicles.model.Incidencia;
import copernic.cat.gestiovehicles.model.EstatIncidencia;
import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.model.VehicleFoto;
import copernic.cat.gestiovehicles.repository.IncidenciaRepository;
import copernic.cat.gestiovehicles.repository.AgentRepository;
import copernic.cat.gestiovehicles.repository.VehicleFotoRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import copernic.cat.gestiovehicles.repository.ClientRepository;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import copernic.cat.gestiovehicles.model.Client;
import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.mongo.HistoricIncidencia;
import copernic.cat.gestiovehicles.repository.HistoricIncidenciaRepository;
import java.util.Objects;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementació del servei d'incidències. Assumim que Vehicle té el camp
 * boolean 'disponible' i que VehicleFoto guarda les dades en bytes.
 */
@Service
public class IncidenciaServiceImpl implements IncidenciaService {

    private static final Logger log
            = LoggerFactory.getLogger(IncidenciaServiceImpl.class);

    private final IncidenciaRepository incidenciaRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleFotoRepository vehicleFotoRepository;
    private final AgentRepository agentRepository;
    private final ClientRepository clientRepository;
    private final LocalitzacioRepository localitzacioRepository;
    private final HistoricIncidenciaRepository historicRepo;

    public IncidenciaServiceImpl(IncidenciaRepository incidenciaRepository,
            VehicleRepository vehicleRepository,
            VehicleFotoRepository vehicleFotoRepository,
            AgentRepository agentRepository,
            ClientRepository clientRepository,
            LocalitzacioRepository localitzacioRepository,
            HistoricIncidenciaRepository historicRepo) {
        this.incidenciaRepository = incidenciaRepository;
        this.vehicleRepository = vehicleRepository;
        this.vehicleFotoRepository = vehicleFotoRepository;
        this.agentRepository = agentRepository;
        this.clientRepository = clientRepository;
        this.localitzacioRepository = localitzacioRepository;
        this.historicRepo = historicRepo;
    }

    /**
     * Obre una nova incidència per a un vehicle i desa opcionalment les
     * fotos/fitxers a la BD (VehicleFoto.imageData).
     *
     * @param incidencia objecte Incidencia amb vehicle.matricula i descripcio
     * mínimament poblats
     * @param files fitxers pujats (pueden ser fotos o PDFs). Pot ser null o
     * buit.
     * @return Incidencia ja guardada amb les fotos associades
     * @throws Exception si el vehicle no existeix o ja té una incidència oberta
     * o hi ha error llegint fitxers
     */
    @Override
    @Transactional
    public Incidencia abrirIncidencia(Incidencia incidencia, List<MultipartFile> files) throws Exception {
        if (incidencia == null) {
            throw new IllegalArgumentException("Incidència no pot ser null.");
        }
        // ✅ Y AQUÍ YA PUEDES USARLO
        log.debug("➡️ abrirIncidencia()");

        log.debug("Incidencia recibida: {}", incidencia);

        if (incidencia.getVehicle() == null || incidencia.getVehicle().getMatricula() == null || incidencia.getVehicle().getMatricula().isBlank()) {
            log.error("❌ Vehicle NULL");
            throw new IllegalArgumentException("Cal indicar la matrícula del vehicle.");
        }

        String matricula = incidencia.getVehicle().getMatricula();
        Optional<Vehicle> optVehicle = vehicleRepository.findById(matricula);
        if (optVehicle.isEmpty()) {
            throw new IllegalArgumentException("Vehicle no trobat amb matrícula: " + matricula);
        }
        Vehicle vehicle = optVehicle.get();

        // No obrir una nova incidència si ja hi ha una oberta (segons l'enunciat)
        List<Incidencia> ultimes = incidenciaRepository.findByVehicleOrderByCreatedAtDesc(vehicle);
        if (!ultimes.isEmpty() && ultimes.get(0).getEstat() == EstatIncidencia.OBERTA) {
            log.error("❌ Ja existeix incidència oberta");
            throw new IllegalStateException("Aquest vehicle ja té una incidència oberta.");
        }

        // Omplir dates/estat mínims i vincular vehicle
        if (incidencia.getDataInici() == null) {
            incidencia.setDataInici(LocalDateTime.now());
        }
        incidencia.setEstat(EstatIncidencia.OBERTA);
        incidencia.setVehicle(vehicle);
// >>> Reemplazar desde "Authentication auth = SecurityContextHolder.getContext().getAuthentication();"
//     hasta "incidencia.setAgent(agent);" por este bloque:

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("Usuari no autenticat");
        }

// Primero: si el controlador ya ha asignado un agent a la incidencia, respetarlo.
        Agent agent = incidencia.getAgent();

        if (agent == null) {
            // No venía el agent desde el form -> intentamos obtenerlo desde el usuari autenticat (si es agent)
            String email = auth.getName(); // username / email del login

            // Intentamos buscar un agent con el email autenticado
            Optional<Agent> optAgent = agentRepository.findByEmail(email);
            if (optAgent.isPresent()) {
                agent = optAgent.get();
                incidencia.setAgent(agent);
            } else {
                // No hay agent con ese email: puede que el usuari sigui ADMIN
                boolean isAdmin = auth.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

                if (isAdmin) {
                    // Si es admin, intentamos asignar el agent de la localitzacio del vehicle
                    if (vehicle.getLocalitzacio() != null) {
                        agent = vehicle.getLocalitzacio().getAgentAssignat();
                    }

                    if (agent == null) {
                        throw new IllegalStateException(
                                "No existeix cap agent associat per l'usuari (ADMIN) ni a la localització del vehicle. "
                                + "Assegura't que la localització té un agent assignat o indica l'agent des del formulari.");
                    }
                    incidencia.setAgent(agent);
                } else {
                    // No és admin i tampoc hi ha agent amb el seu email -> error aclaratorio
                    throw new IllegalStateException("No existeix cap agent amb email: " + email);
                }
            }
        }

// Ahora 'agent' está asignado (venga del form, del usuari agent, o de la localitzacio si admin)
// Log informativo
        log.debug("👤 Agent assignat a la incidència: {} (dni={})",
                agent != null ? agent.getNom() : "null",
                agent != null ? agent.getDni() : "null");

        // --- NUEVA VALIDACIÓN: el agent i el vehicle han d'estar a la mateixa localitzacio
        Localitzacio agentLoc = agent.getLocalitzacio();
        Localitzacio vehicleLoc = vehicle.getLocalitzacio();

        if (agentLoc == null || vehicleLoc == null) {
            // Si no hi ha localitzacio definida, bloquegem l'obertura
            throw new IllegalStateException("No pots obrir una incidència: localització no definida per a agent o vehicle.");
        }

        if (!Objects.equals(agentLoc.getCodiPostal(), vehicleLoc.getCodiPostal())) {
            throw new IllegalStateException("No pots obrir una incidència: l'agent no està a la mateixa localització del vehicle.");
        }

        if (incidencia.getClientDni() != null && !incidencia.getClientDni().isBlank()) {
            Client client = clientRepository.findById(incidencia.getClientDni())
                    .orElseThrow(() -> new IllegalArgumentException("Client no trobat per DNI: " + incidencia.getClientDni()));
            incidencia.setClient(client); // también actualiza clientDni via setClient
            log.debug("Client assignat a la incidència: {}", client.getNom());
        }

// ---------------- manejar LOCALITZACIO (si viene del form via localitzacioCodiPostal) ----------------
        if (incidencia.getLocalitzacioCodiPostal() != null && !incidencia.getLocalitzacioCodiPostal().isBlank()) {
            Localitzacio loc = localitzacioRepository.findById(incidencia.getLocalitzacioCodiPostal())
                    .orElseThrow(() -> new IllegalArgumentException("Localitzacio no trobada: " + incidencia.getLocalitzacioCodiPostal()));
            incidencia.setLocalitzacio(loc);
            log.debug("Localitzacio assignada: {}", loc.getNom());
        }

        // Guardem la incidència abans d'afegir fotos (necessitem l'ID per la relació)
        Incidencia guardada = incidenciaRepository.save(incidencia);

        log.debug("✅ Incidència guardada amb ID {}", incidencia.getId());

        // Marcar vehicle com a no disponible i guardar
        vehicle.setDisponible(false);
        vehicleRepository.save(vehicle);

        // Processar i guardar fitxers a la BD com a VehicleFoto (LONGBLOB)
        if (files != null && !files.isEmpty()) {
            for (MultipartFile f : files) {
                if (f == null || f.isEmpty()) {
                    continue;
                }
                VehicleFoto foto = new VehicleFoto();
                try {
                    foto.setImageData(f.getBytes());          // byte[] al LONGBLOB
                } catch (IOException e) {
                    throw new IOException("Error llegint fitxer: " + f.getOriginalFilename(), e);
                }
                foto.setContentType(f.getContentType());
                foto.setVehicle(vehicle);
                foto.setIncidencia(guardada);
                vehicleFotoRepository.save(foto);

                // Actualitzem la llista de fotos en l'entitat Incidencia
                guardada.addFoto(foto);
            }
        }

        // Retornem la incidència amb fotos persistides
        return incidenciaRepository.save(guardada);
    }

    /**
     * Tanca una incidència: marca-la com TANCADA, posa dataFi i torna a posar
     * el vehicle disponible.
     *
     * @param incidenciaId id de la incidència a tancar
     * @return Incidencia actualitzada i guardada
     */
    @Override
    @Transactional
    public Incidencia tancarIncidencia(Long idIncidencia) {

        Incidencia inc = incidenciaRepository.findById(idIncidencia)
                .orElseThrow(() -> new IllegalArgumentException("Incidència no trobada amb id: " + idIncidencia));

        Vehicle vehicle = inc.getVehicle();
        if (vehicle == null) {
            throw new IllegalStateException("La incidència no té vehicle associat");
        }

        // 1) cerrar en SQL
        inc.setEstat(EstatIncidencia.TANCADA);
        if (inc.getDataFi() == null) {
            inc.setDataFi(LocalDateTime.now());
        }

        Incidencia guardada = incidenciaRepository.save(inc);

        // 2) copiar a Mongo (histórico)
        HistoricIncidencia h = new HistoricIncidencia();
        h.setIdIncidencia(guardada.getId());
        h.setMatricula(vehicle.getMatricula());
        h.setDescripcio(guardada.getDescripcio());
        h.setCost(guardada.getCost());
        h.setDataInici(guardada.getDataInici());
        h.setDataFi(guardada.getDataFi());
        h.setImputableClient(guardada.isImputableClient());
        h.setDataHora(guardada.getDataFi());

        long hores = Duration.between(
                guardada.getDataInici(),
                guardada.getDataFi() != null ? guardada.getDataFi() : LocalDateTime.now()
        ).toHours();
        h.setHoresDurada(hores);

        historicRepo.save(h);

        // 3) fotos + borrar SQL (como tú ya haces)
        if (guardada.getFotos() != null && !guardada.getFotos().isEmpty()) {
            vehicleFotoRepository.deleteAll(guardada.getFotos());
        }
        incidenciaRepository.deleteById(guardada.getId());

        // 4) ✅ disponibilidad correcta:
        // si queda ALGUNA incidencia OBERTA de ese vehículo => disponible=false
        boolean quedaOberta = incidenciaRepository.findByVehicleOrderByCreatedAtDesc(vehicle)
                .stream()
                .anyMatch(x -> x.getEstat() == EstatIncidencia.OBERTA);

        vehicle.setDisponible(!quedaOberta);
        vehicleRepository.save(vehicle);

        return guardada;
    }

    @Override
    @Transactional
    public Incidencia modificarIncidencia(
            Long incidenciaId,
            Incidencia dadesNovas,
            List<MultipartFile> files
    ) throws Exception {

        log.debug("➡️ modificarIncidencia({})", incidenciaId);

        Incidencia existent = incidenciaRepository.findById(incidenciaId)
                .orElseThrow(() -> new IllegalArgumentException(
                "Incidència no trobada amb id: " + incidenciaId));

        // 🔒 Regla de negocio
        if (existent.getEstat() == EstatIncidencia.TANCADA) {
            throw new IllegalStateException("No es pot modificar una incidència tancada");
        }

        // 🔁 NO permitimos cambiar vehículo ni agente
        // (simplemente NO los tocamos)
        // ✏️ Campos modificables
        existent.setDescripcio(dadesNovas.getDescripcio());
        existent.setCost(dadesNovas.getCost());
        existent.setDataInici(dadesNovas.getDataInici());
        existent.setDataFi(dadesNovas.getDataFi());

        Vehicle vehicle = existent.getVehicle();

        // 🚗 Disponibilidad según fechas
        if (existent.getDataFi() != null) {
            vehicle.setDisponible(true);
        } else {
            vehicle.setDisponible(false);
        }
        vehicleRepository.save(vehicle);

        // 📸 Añadir nuevas fotos (opcional, no borrar las existentes)
        if (files != null && !files.isEmpty()) {
            for (MultipartFile f : files) {
                if (f == null || f.isEmpty()) {
                    continue;
                }

                VehicleFoto foto = new VehicleFoto();
                foto.setImageData(f.getBytes());
                foto.setContentType(f.getContentType());
                foto.setVehicle(vehicle);
                foto.setIncidencia(existent);

                vehicleFotoRepository.save(foto);
                existent.addFoto(foto);
            }
        }
        if (dadesNovas.getClientDni() != null && !dadesNovas.getClientDni().isBlank()) {
            if (!Objects.equals(existent.getClientDni(), dadesNovas.getClientDni())) {
                Client client = clientRepository.findById(dadesNovas.getClientDni())
                        .orElseThrow(() -> new IllegalArgumentException("Client no trobat per DNI: " + dadesNovas.getClientDni()));
                existent.setClient(client);
            }
        }

// Permitir cambiar localitzacio si se envía localitzacioCodiPostal
        if (dadesNovas.getLocalitzacioCodiPostal() != null && !dadesNovas.getLocalitzacioCodiPostal().isBlank()) {
            Localitzacio loc = localitzacioRepository.findById(dadesNovas.getLocalitzacioCodiPostal())
                    .orElseThrow(() -> new IllegalArgumentException("Localitzacio no trobada: " + dadesNovas.getLocalitzacioCodiPostal()));
            existent.setLocalitzacio(loc);
        }

        log.debug("✅ Incidència {} modificada correctament", existent.getId());
        return incidenciaRepository.save(existent);
    }

    @Override
    @Transactional
    public void eliminarFotoDeIncidencia(Long incidenciaId, Long fotoId) {
        log.debug("➡️ eliminarFotoDeIncidencia(inc={}, foto={})", incidenciaId, fotoId);

        Incidencia inc = incidenciaRepository.findById(incidenciaId)
                .orElseThrow(() -> new IllegalArgumentException("Incidència no trobada: " + incidenciaId));

        VehicleFoto foto = inc.getFotos().stream()
                .filter(f -> f.getId().equals(fotoId))
                .findFirst()
                .orElse(null);

        if (foto == null) {
            log.warn("⚠️ Foto {} no trobada dins la incidència {}", fotoId, incidenciaId);
            return;
        }

        // 1) remove from parent collection (this will mark orphan)
        inc.removeFoto(foto);

        // 2) explicitly delete the child row to be sure (some JPA providers/edge cases)
        if (vehicleFotoRepository.existsById(fotoId)) {
            vehicleFotoRepository.deleteById(fotoId);
            log.debug("🗑️ VehicleFoto {} eliminada de la taula vehicle_fotos", fotoId);
        }

        // 3) save parent (persist changes)
        incidenciaRepository.save(inc);
        log.debug("✅ Incidència {} guardada després d'eliminar la foto", incidenciaId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Incidencia> filtrarIncidencies(String matricula, String localitzacioCodiPostal, String dniClient, EstatIncidencia estat) {
        log.debug("➡️ filtrarIncidencies(matricula={}, localitzacio={}, dni={}, estat={})",
                matricula, localitzacioCodiPostal, dniClient, estat);

        // Normalizar inputs: convertir "" a null para que la query funcione con los :param IS NULL
        if (matricula != null && matricula.isBlank()) {
            matricula = null;
        }
        if (localitzacioCodiPostal != null && localitzacioCodiPostal.isBlank()) {
            localitzacioCodiPostal = null;
        }
        if (dniClient != null && dniClient.isBlank()) {
            dniClient = null;
        }

        List<Incidencia> result = incidenciaRepository.filtrar(matricula, localitzacioCodiPostal, dniClient, estat);
        log.debug("🔎 Resultat filtrat: {} incidències", result.size());
        return result;
    }

}
