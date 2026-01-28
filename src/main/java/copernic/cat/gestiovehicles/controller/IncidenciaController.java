package copernic.cat.gestiovehicles.controller;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.model.*;
import copernic.cat.gestiovehicles.repository.*;
import copernic.cat.gestiovehicles.service.IncidenciaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication; // Necesario para verificar roles
import org.springframework.security.core.authority.SimpleGrantedAuthority; // Necesario para roles

import java.security.Principal;
import java.util.List;
import copernic.cat.gestiovehicles.repository.VehicleFotoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;

@Controller
@RequestMapping("/incidencies")
public class IncidenciaController {

    private static final Logger log = LoggerFactory.getLogger(IncidenciaController.class);

    private final IncidenciaService incidenciaService;
    private final VehicleRepository vehicleRepository;
    private final UsuariRepository usuariRepository;
    private final IncidenciaRepository incidenciaRepository;
    private final VehicleFotoRepository vehicleFotoRepository;
    private final ClientRepository clientRepository;
    private final LocalitzacioRepository localitzacioRepository;

    public IncidenciaController(IncidenciaService incidenciaService,
            VehicleRepository vehicleRepository,
            UsuariRepository usuariRepository,
            IncidenciaRepository incidenciaRepository,
            VehicleFotoRepository vehicleFotoRepository,
            ClientRepository clientRepository,
            LocalitzacioRepository localitzacioRepository) {
        this.incidenciaService = incidenciaService;
        this.vehicleRepository = vehicleRepository;
        this.usuariRepository = usuariRepository;
        this.incidenciaRepository = incidenciaRepository;
        this.vehicleFotoRepository = vehicleFotoRepository;
        this.clientRepository = clientRepository;
        this.localitzacioRepository = localitzacioRepository;
    }

    // --- 🔥 MÉTODO HELPER PARA VALIDAR PERMISOS (RF60, RF61, RF118) ---
    private boolean validarPermisGestio(Usuaris usuari, Vehicle vehicle, Authentication auth) {
        // 1. Si es ADMIN, permiso total
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            return true;
        }

        // 2. Si es AGENT, comprobar localización
        if (usuari instanceof Agent) {
            Agent agent = (Agent) usuari;
            // Si el agente o el vehículo no tienen localitzacio, denegar (safety check)
            if (agent.getLocalitzacio() == null || vehicle.getLocalitzacio() == null) {
                return false;
            }
            // Comprobar coincidencia de CP
            return agent.getLocalitzacio().getCodiPostal()
                    .equals(vehicle.getLocalitzacio().getCodiPostal());
        }

        // Cualquier otro rol (Cliente, etc.) denegado
        return false;
    }
    // ------------------------------------------------------------------

    @GetMapping("/crear")
    public String mostrarFormCrear(@RequestParam(value = "vehicleMatricula", required = false) String vehicleMatricula,
            Model model, Principal principal) {
        Incidencia incidencia = new Incidencia();

        // Obtener usuario actual y sus permisos
        Usuaris usuari = usuariRepository.findByEmail(principal.getName());
        Authentication auth = (Authentication) principal;
        boolean isAdmin = auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

        // --- LÓGICA DE FILTRADO DE VEHÍCULOS (Tu sugerencia) ---
        List<Vehicle> llistaVehicles;
        if (isAdmin) {
            // El admin ve todos los vehículos
            llistaVehicles = vehicleRepository.findAll();
        } else if (usuari instanceof Agent agent) {
            // El agente solo ve los de su localización
            if (agent.getLocalitzacio() != null) {
                llistaVehicles = vehicleRepository.findByLocalitzacio(agent.getLocalitzacio());
            } else {
                llistaVehicles = List.of(); // Si el agente no tiene sede asignada, no ve coches
            }
        } else {
            llistaVehicles = List.of();
        }

        // Si viene una matrícula por URL (ej: desde la ficha del coche)
        if (vehicleMatricula != null) {
            vehicleRepository.findById(vehicleMatricula).ifPresent(v -> {
                incidencia.setVehicle(v);
                // Si es agente, validar que el coche de la URL sea de su sede
                if (!isAdmin && !validarPermisGestio(usuari, v, auth)) {
                    // Podrías redirigir con error si intentan forzar un coche que no es suyo
                }
            });
        }

        if (usuari instanceof Agent agent) {
            // AGENT → solo su localización
            model.addAttribute(
                    "localitzacions",
                    List.of(agent.getLocalitzacio())
            );
        } else {
            // ADMIN → todas
            model.addAttribute(
                    "localitzacions",
                    localitzacioRepository.findAll()
            );
        }

        model.addAttribute("incidencia", incidencia);
        model.addAttribute("vehicles", llistaVehicles);
        model.addAttribute("clients", clientRepository.findAll());

        return "incidencia-form";
    }

    @PostMapping("/crear")
    public String crearIncidencia(
            @Valid @ModelAttribute("incidencia") Incidencia incidencia,
            BindingResult bindingResult,
            @RequestParam(value = "files", required = false) List<MultipartFile> files,
            Principal principal,
            Model model) {

        if (bindingResult.hasErrors()) {
            actualizarModeloForm(model, principal); // Método helper para no repetir código
            return "incidencia-form";
        }

        Usuaris usuariActiu = usuariRepository.findByEmail(principal.getName());
        Authentication auth = (Authentication) principal;

        // 1. Recuperar el vehículo real para tener su localización
        Vehicle vehicleDB = vehicleRepository.findById(incidencia.getVehicle().getMatricula())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle no trobat"));

        // 2. Validar permisos (Admin o Agente de la zona)
        if (!validarPermisGestio(usuariActiu, vehicleDB, auth)) {
            actualizarModeloForm(model, principal);
            model.addAttribute("error", "No tens permisos para gestionar este vehículo.");
            return "incidencia-form";
        }

        // 3. --- SOLUCIÓN AL ERROR DEL ADMIN ---
        // La entidad Incidencia requiere un Agent. 
        if (usuariActiu instanceof Agent) {
            incidencia.setAgent((Agent) usuariActiu);
        } else {
            // Si es ADMIN, asignamos el agente que está asignado a la localización del vehículo
            Agent agentLocal = vehicleDB.getLocalitzacio().getAgentAssignat();
            if (agentLocal == null) {
                actualizarModeloForm(model, principal);
                model.addAttribute("error", "Aquest vehicle està en una sede sense agente assignat. No es pot crear la incidència.");
                return "incidencia-form";
            }
            incidencia.setAgent(agentLocal);
        }

        incidencia.setVehicle(vehicleDB);

        try {
            incidenciaService.abrirIncidencia(incidencia, files);
        } catch (Exception e) {
            actualizarModeloForm(model, principal);
            model.addAttribute("error", e.getMessage());
            return "incidencia-form";
        }

        return "redirect:/incidencies/list";
    }

    /**
     * Método auxiliar para recargar los datos del formulario si hay error
     */
    private void actualizarModeloForm(Model model, Principal principal) {
        Usuaris usuari = usuariRepository.findByEmail(principal.getName());
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            model.addAttribute("vehicles", vehicleRepository.findAll());
        } else if (usuari instanceof Agent agent) {
            model.addAttribute("vehicles", vehicleRepository.findByLocalitzacio(agent.getLocalitzacio()));
        }

        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        model.addAttribute("clients", clientRepository.findAll()); // ✅ AÑADIR
    }

    @GetMapping("/list")
    public String llistarIncidencies(
            @RequestParam(value = "matricula", required = false) String matricula,
            @RequestParam(value = "localitzacio", required = false) String localitzacioCodiPostal,
            @RequestParam(value = "dni", required = false) String dniClient,
            @RequestParam(value = "estat", required = false) EstatIncidencia estat,
            Model model,
            Principal principal) {

        List<Incidencia> llista;
        if (matricula == null && localitzacioCodiPostal == null && dniClient == null && estat == null) {
            llista = incidenciaRepository.findAll();
        } else {
            llista = incidenciaService.filtrarIncidencies(matricula, localitzacioCodiPostal, dniClient, estat);
        }

        model.addAttribute("incidencies", llista);
        model.addAttribute("filterMatricula", matricula);
        model.addAttribute("filterLocalitzacio", localitzacioCodiPostal);
        model.addAttribute("filterDni", dniClient);
        model.addAttribute("filterEstat", estat);
        model.addAttribute("localitzacions", localitzacioRepository.findAll());

        // 🔥 Pasar ID de localización del agente actual a la vista para ocultar botones
        if (principal != null) {
            Usuaris usuari = usuariRepository.findByEmail(principal.getName());
            if (usuari instanceof Agent) {
                Agent agent = (Agent) usuari;
                if (agent.getLocalitzacio() != null) {
                    model.addAttribute("agentLocalitzacioId", agent.getLocalitzacio().getCodiPostal());
                }
            }
        }

        return "incidencia-list";
    }

    @PostMapping("/tancar/{id}")
    public String tancarIncidencia(
            @PathVariable Long id,
            @RequestParam(value = "costFinal", required = false) Double costFinal,
            Principal principal
    ) {
        Incidencia incidencia = incidenciaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Incidència no trobada"));

        // Principal puede ser null en algunos flujos (por seguridad)
        if (principal == null) {
            return "redirect:/incidencies/list?error=NoAuth";
        }

        Usuaris usuari = usuariRepository.findByEmail(principal.getName());
        if (usuari == null) {
            return "redirect:/incidencies/list?error=NoUser";
        }

        // Authentication se obtiene del SecurityContext, no casteando Principal
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/incidencies/list?error=NoAuth";
        }

        // Validación de permisos
        if (!validarPermisGestio(usuari, incidencia.getVehicle(), auth)) {
            return "redirect:/incidencies/list?error=NoPermisTancar";
        }

        // ✅ Llamar a la versión correcta del service (la que copia a Mongo)
        incidenciaService.tancarIncidencia(id, costFinal);

        return "redirect:/incidencies/list";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormEditar(@PathVariable Long id, Model model, Principal principal) {
        Incidencia incidencia = incidenciaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Incidència no trobada"));

        if (incidencia.getEstat() == EstatIncidencia.TANCADA) {
            return "redirect:/incidencies/list";
        }

        // 🔥 VALIDACIÓN DE SEGURIDAD
        Usuaris usuari = usuariRepository.findByEmail(principal.getName());
        Authentication auth = (Authentication) principal;
        if (!validarPermisGestio(usuari, incidencia.getVehicle(), auth)) {
            return "redirect:/incidencies/list?error=NoPermisEditar";
        }

        model.addAttribute("incidencia", incidencia);
        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        return "incidencia-edit";
    }

    @PostMapping("/editar/{id}")
    public String modificarIncidencia(
            @PathVariable Long id,
            @ModelAttribute Incidencia incidenciaForm, // Ojo, esto es el form binding
            @RequestParam(value = "files", required = false) List<MultipartFile> files,
            Model model,
            Principal principal
    ) {
        // Recuperar la original para verificar permisos sobre el vehículo original
        Incidencia incidenciaOriginal = incidenciaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existeix"));

        // 🔥 VALIDACIÓN DE SEGURIDAD
        Usuaris usuari = usuariRepository.findByEmail(principal.getName());
        Authentication auth = (Authentication) principal;

        if (!validarPermisGestio(usuari, incidenciaOriginal.getVehicle(), auth)) {
            return "redirect:/incidencies/list?error=NoPermisModificar";
        }

        try {
            incidenciaService.modificarIncidencia(id, incidenciaForm, files);
        } catch (Exception e) {
            log.error("🔥 Error modificant incidència", e);
            model.addAttribute("incidencia", incidenciaForm);
            return "incidencia-edit";
        }

        return "redirect:/incidencies/list";
    }

    // ... Resto de métodos (consultar, fitxer, eliminarFoto) se mantienen igual ...
    // Solo asegúrate que eliminarFoto también verifique permisos si quieres ser estricto.
    @GetMapping("/consultar/{id}")
    public String consultarIncidencia(@PathVariable Long id, Model model) {
        Incidencia incidencia = incidenciaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Incidència no trobada: " + id));
        model.addAttribute("incidencia", incidencia);
        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        return "incidencia-consulta";
    }

    @GetMapping("/fitxer/{id}")
    @ResponseBody
    public ResponseEntity<byte[]> servirFitxer(@PathVariable Long id) {
        VehicleFoto foto = vehicleFotoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Fitxer no trobat"));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, foto.getContentType())
                .body(foto.getImageData());
    }

    @PostMapping("/foto/eliminar/{fotoId}")
    public String eliminarFoto(@PathVariable Long fotoId, @RequestParam Long incidenciaId, Principal principal) {
        // Opcional: Validar permisos aquí también usando validarPermisGestio
        try {
            incidenciaService.eliminarFotoDeIncidencia(incidenciaId, fotoId);
        } catch (Exception e) {
            log.error("Error eliminant foto", e);
        }
        return "redirect:/incidencies/editar/" + incidenciaId;
    }
}
