package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.EstatIncidencia;
import copernic.cat.gestiovehicles.model.EstatReserva;
import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.model.TipusVehicle;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.model.VehicleFoto;
import copernic.cat.gestiovehicles.repository.IncidenciaRepository;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import copernic.cat.gestiovehicles.repository.ReservaRepository;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import copernic.cat.gestiovehicles.repository.VehicleFotoRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import jakarta.validation.Valid;
import java.util.Collections;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vehicles")
public class VehicleController {

    private final VehicleFotoRepository vehicleFotoRepository;
    private final VehicleRepository vehicleRepository;
    private final LocalitzacioRepository localitzacioRepository;
    private final UsuariRepository usuariRepository;
    private final IncidenciaRepository incidenciaRepository;
    private final ReservaRepository reservaRepository;

    public VehicleController(
            VehicleFotoRepository vehicleFotoRepository,
            VehicleRepository vehicleRepository,
            LocalitzacioRepository localitzacioRepository,
            UsuariRepository usuariRepository,
            IncidenciaRepository incidenciaRepository,
            ReservaRepository reservaRepository
    ) {
        this.vehicleFotoRepository = vehicleFotoRepository;
        this.vehicleRepository = vehicleRepository;
        this.localitzacioRepository = localitzacioRepository;
        this.usuariRepository = usuariRepository;
        this.incidenciaRepository = incidenciaRepository;
        this.reservaRepository = reservaRepository;
    }

    // --- MÉTODOS AUXILIARES PRIVADOS ---
    private Agent getAgentAutenticat() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            Usuaris usuari = usuariRepository.findByEmail(auth.getName());
            if (usuari instanceof Agent) {
                return (Agent) usuari;
            }
        }
        return null;
    }

    private boolean esAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    // LISTA
    @GetMapping
    public String llistarVehicles(
            @RequestParam(required = false) String modelFiltre,
            @RequestParam(required = false) java.math.BigDecimal preuMax,
            @RequestParam(required = false) String localitzacio,
            Model model
    ) {

        // 1) Base: todos los vehículos
        List<Vehicle> vehicles = vehicleRepository.findAll();

        // 2) Filtro por modelo (contiene)
        if (modelFiltre != null && !modelFiltre.isBlank()) {
            String txt = modelFiltre.trim().toLowerCase();
            vehicles = vehicles.stream()
                    .filter(v -> v.getModel() != null && v.getModel().toLowerCase().contains(txt))
                    .toList();
        }

        // 3) Filtro por precio máximo
        if (preuMax != null) {
            vehicles = vehicles.stream()
                    .filter(v -> v.getPreuDia() != null && v.getPreuDia().compareTo(preuMax) <= 0)
                    .toList();
        }

        // 4) Filtro por localización (codiPostal)
        if (localitzacio != null && !localitzacio.isBlank()) {
            String cp = localitzacio.trim();
            vehicles = vehicles.stream()
                    .filter(v -> v.getLocalitzacio() != null
                    && cp.equals(v.getLocalitzacio().getCodiPostal()))
                    .toList();
        }

        // 5) Guardar resultado
        model.addAttribute("vehicles", vehicles);

        // ✅ para llenar el select del filtro de localización
        model.addAttribute("localitzacions", localitzacioRepository.findAll());

        // --- TU PARTE: Obtener localitzacio del agent autenticado ---
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            String username = auth.getName();
            Usuaris usuari = usuariRepository.findByEmail(username);
            if (usuari instanceof Agent) {
                Agent agent = (Agent) usuari;
                Localitzacio loc = agent.getLocalitzacio();
                if (loc != null) {
                    model.addAttribute("agentLocalitzacioId", loc.getCodiPostal());
                }
            }
        }

        return "vehicle-list";
    }

    // FORM NUEVO
    @GetMapping("/nou")
    public String mostrarFormulariNou(Model model) {
        model.addAttribute("vehicle", new Vehicle());
        model.addAttribute("tipusVehicles", TipusVehicle.values());

        model.addAttribute("mode", "create");

        Agent agent = getAgentAutenticat();
        if (agent != null && agent.getLocalitzacio() != null) {
            // Si es agente, solo le pasamos su localización
            model.addAttribute("localitzacions", Collections.singletonList(agent.getLocalitzacio()));
            // Pasamos un flag para bloquear el select en la vista si queremos
            model.addAttribute("isAgent", true);
        } else {
            // Si es admin, todas
            model.addAttribute("localitzacions", localitzacioRepository.findAll());
            model.addAttribute("isAgent", false);
        }
        return "vehicle-form";
    }

    // CREAR
    // CREAR
    @PostMapping("/nou")
    public String crearVehicle(
            @Valid @ModelAttribute("vehicle") Vehicle vehicle,
            BindingResult result,
            @RequestParam(value = "localitzacioCodiPostal", required = false) String localitzacioCodiPostal,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            Model model
    ) {
        Agent agent = getAgentAutenticat();

        // Si es agente, forzamos su localización
        if (agent != null && agent.getLocalitzacio() != null) {
            localitzacioCodiPostal = agent.getLocalitzacio().getCodiPostal();
        }

        // Validación localització
        if (localitzacioCodiPostal == null || localitzacioCodiPostal.isBlank()) {
            result.rejectValue("localitzacio", "NotNull", "La localització és obligatòria");
        }

        // Validación min/max dies
        if (vehicle.getMinDiesLloguer() != null && vehicle.getMaxDiesLloguer() != null
                && vehicle.getMinDiesLloguer() > vehicle.getMaxDiesLloguer()) {
            result.rejectValue("minDiesLloguer", "invalid",
                    "Els dies mínims no poden ser més grans que els dies màxims");
            result.rejectValue("maxDiesLloguer", "invalid",
                    "Els dies màxims han de ser igual o més grans que els dies mínims");
        }

        // Si hay errores de validación -> volver al form con TODO cargado
        if (result.hasErrors()) {
            carregarModelVehicleForm(model, agent);
            return "vehicle-form";
        }

        // Normalizar matrícula (antes de comprobar si existe)
        if (vehicle.getMatricula() != null) {
            vehicle.setMatricula(vehicle.getMatricula().trim().toUpperCase());
        }

        // Matrícula repetida -> volver al form con TODO cargado
        if (vehicleRepository.existsById(vehicle.getMatricula())) {
            carregarModelVehicleForm(model, agent);
            model.addAttribute("errorMatricula", "La matrícula ja està registrada");
            return "vehicle-form";
        }

        // Buscar localització
        Localitzacio loc = localitzacioRepository.findById(localitzacioCodiPostal)
                .orElseThrow(() -> new IllegalArgumentException("Localització no trobada"));

        // Comprobar capacidad
        long ocupats = vehicleRepository.countByLocalitzacio_CodiPostal(localitzacioCodiPostal);
        if (ocupats >= loc.getCapacitatVehicles()) {
            carregarModelVehicleForm(model, agent);
            model.addAttribute("errorLocalitzacio",
                    "Aquesta localització ja està plena (" + ocupats + "/" + loc.getCapacitatVehicles() + ")");
            return "vehicle-form";
        }

        // Guardar
        vehicle.setLocalitzacio(loc);
        vehicleRepository.save(vehicle);

        // Guardar foto opcional
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                VehicleFoto foto = new VehicleFoto();
                foto.setVehicle(vehicle);
                foto.setContentType(imageFile.getContentType());
                foto.setImageData(imageFile.getBytes());
                vehicleFotoRepository.save(foto);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return "redirect:/vehicles";
    }

    private void carregarModelVehicleForm(Model model, Agent agent) {
        model.addAttribute("tipusVehicles", TipusVehicle.values());
        model.addAttribute("mode", "create");

        if (agent != null && agent.getLocalitzacio() != null) {
            model.addAttribute("localitzacions", Collections.singletonList(agent.getLocalitzacio()));
            model.addAttribute("isAgent", true);
        } else {
            model.addAttribute("localitzacions", localitzacioRepository.findAll());
            model.addAttribute("isAgent", false);
        }
    }

    // DETALLE
    @GetMapping("/{matricula}")
    public String veureDetall(@PathVariable String matricula, Model model) {
        Vehicle vehicle = vehicleRepository.findById(matricula.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle no trobat"));
        model.addAttribute("vehicle", vehicle);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            String username = auth.getName();
            Usuaris usuari = usuariRepository.findByEmail(username);
            if (usuari instanceof Agent) {
                Agent agent = (Agent) usuari;
                if (agent.getLocalitzacio() != null) {
                    model.addAttribute("agentLocalitzacioId", agent.getLocalitzacio().getCodiPostal());
                }
            }
        }

        return "vehicle-detail";
    }

    // FOTO
    @GetMapping("/{matricula}/foto")
    @ResponseBody
    public ResponseEntity<byte[]> mostrarFoto(@PathVariable String matricula) {

        return vehicleFotoRepository
                .findFirstByVehicle_Matricula(matricula.toUpperCase())
                .map(foto -> ResponseEntity.ok()
                .header("Content-Type", foto.getContentType())
                .header("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0")
                .header("Pragma", "no-cache")
                .header("Expires", "0")
                .body(foto.getImageData()))
                .orElse(ResponseEntity.notFound().build());
    }

    // FORM EDITAR
    @PreAuthorize("hasRole('ADMIN') or @vehicleSecurity.esDeLaSevaLocalitzacio(authentication, #matricula)")
    @GetMapping("/{matricula}/editar")
    public String editarVehicle(@PathVariable String matricula, Model model) {
        Vehicle vehicle = vehicleRepository.findById(matricula.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle no trobat"));

        model.addAttribute("vehicle", vehicle);
        model.addAttribute("mode", "edit");
        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        model.addAttribute("tipusVehicles", TipusVehicle.values());

        Agent agent = getAgentAutenticat();
        if (agent != null) {
            // El agente solo ve su localización en la lista (no puede mover el vehículo a otro sitio)
            model.addAttribute("localitzacions", Collections.singletonList(agent.getLocalitzacio()));
            model.addAttribute("isAgent", true);
        } else {
            model.addAttribute("localitzacions", localitzacioRepository.findAll());
            model.addAttribute("isAgent", false);
        }
        return "vehicle-form";
    }

    // GUARDAR EDICIÓN
    @PreAuthorize("hasRole('ADMIN') or @vehicleSecurity.esDeLaSevaLocalitzacio(authentication, #matricula)")
    @PostMapping("/{matricula}/editar")
    public String guardarEdicio(
            @PathVariable String matricula,
            @Valid @ModelAttribute("vehicle") Vehicle formVehicle,
            BindingResult result,
            @RequestParam(value = "localitzacioCodiPostal", required = false) String localitzacioCodiPostal,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            Model model
    ) {
        Agent agent = getAgentAutenticat();
        if (agent != null) {
            localitzacioCodiPostal = agent.getLocalitzacio().getCodiPostal();
        }

        if (localitzacioCodiPostal == null || localitzacioCodiPostal.isBlank()) {
            result.rejectValue("localitzacio", "NotNull", "La localització és obligatòria");
        }

        if (result.hasErrors()) {
            model.addAttribute("mode", "edit");
            model.addAttribute("localitzacions", localitzacioRepository.findAll());
            return "vehicle-form";
        }

        Vehicle vehicle = vehicleRepository.findById(matricula.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle no trobat"));

        vehicle.setModel(formVehicle.getModel());
        vehicle.setTipus(formVehicle.getTipus());
        vehicle.setColor(formVehicle.getColor());
        vehicle.setPotencia(formVehicle.getPotencia());
        vehicle.setPreuDia(formVehicle.getPreuDia());
        vehicle.setFiansaStandard(formVehicle.getFiansaStandard());
        vehicle.setKmLimit(formVehicle.getKmLimit());
        vehicle.setMinDiesLloguer(formVehicle.getMinDiesLloguer());
        vehicle.setMaxDiesLloguer(formVehicle.getMaxDiesLloguer());
        vehicle.setComentariPrivat(formVehicle.getComentariPrivat());

        String currentCodiPostal = (vehicle.getLocalitzacio() != null)
                ? vehicle.getLocalitzacio().getCodiPostal()
                : null;

        boolean cambia = (currentCodiPostal == null) || !currentCodiPostal.equals(localitzacioCodiPostal);

        if (cambia) {
            Localitzacio nova = localitzacioRepository.findById(localitzacioCodiPostal)
                    .orElseThrow(() -> new IllegalArgumentException("Localització no trobada"));

            long ocupats = vehicleRepository.countByLocalitzacio_CodiPostal(localitzacioCodiPostal);
            if (ocupats >= nova.getCapacitatVehicles()) {
                model.addAttribute("mode", "edit");
                model.addAttribute("localitzacions", localitzacioRepository.findAll());
                model.addAttribute("errorLocalitzacio",
                        "Aquesta localització ja està plena (" + ocupats + "/" + nova.getCapacitatVehicles() + ")");
                return "vehicle-form";
            }

            vehicle.setLocalitzacio(nova);
        }
        if (vehicle.getMinDiesLloguer() != null && vehicle.getMaxDiesLloguer() != null
                && vehicle.getMinDiesLloguer() > vehicle.getMaxDiesLloguer()) {
            result.rejectValue("minDiesLloguer", "invalid", "Els dies mínims no poden ser més grans que els dies màxims");
            result.rejectValue("maxDiesLloguer", "invalid", "Els dies màxims han de ser igual o més grans que els dies mínims");
        }

        vehicleRepository.save(vehicle);

        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                VehicleFoto foto = vehicleFotoRepository
                        .findFirstByVehicle_Matricula(matricula.toUpperCase())
                        .orElseGet(() -> {
                            VehicleFoto nf = new VehicleFoto();
                            nf.setVehicle(vehicle);
                            return nf;
                        });

                foto.setContentType(imageFile.getContentType());
                foto.setImageData(imageFile.getBytes());
                vehicleFotoRepository.save(foto);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return "redirect:/vehicles/" + matricula.toUpperCase();
    }

    // ELIMINAR
    @PreAuthorize("hasRole('ADMIN') or @vehicleSecurity.esDeLaSevaLocalitzacio(authentication, #matricula)")
    @PostMapping("/{matricula}/eliminar")
    @Transactional
    public String eliminarVehicle(@PathVariable String matricula, RedirectAttributes ra) {

        String mat = matricula.toUpperCase().trim();

        // 1) Bloquear si hay INCIDENCIA ABIERTA
        if (incidenciaRepository.existsByVehicle_MatriculaAndEstat(mat, EstatIncidencia.OBERTA)) {
            ra.addFlashAttribute("error", "No es pot eliminar el vehicle: té una incidència OBERTA.");
            return "redirect:/vehicles";
        }

        // 2) Bloquear si hay RESERVA ACTIVA (pon aquí el estado correcto)
        if (reservaRepository.existsByVehicle_MatriculaIgnoreCaseAndEstat(mat, EstatReserva.ACTIVA)) {
            ra.addFlashAttribute("error", "No es pot eliminar el vehicle: té una reserva ACTIVA.");
            return "redirect:/vehicles";
        }

        // 3) Si no hay nada activo -> borrar dependencias SQL
        vehicleFotoRepository.deleteByVehicle_MatriculaIgnoreCase(mat);
        incidenciaRepository.deleteByVehicle_MatriculaIgnoreCase(mat);
        reservaRepository.deleteByVehicle_MatriculaIgnoreCase(mat);

        // 4) Borrar vehicle
        vehicleRepository.deleteById(mat);

        ra.addFlashAttribute("ok", "Vehicle eliminat correctament.");
        return "redirect:/vehicles";
    }

    // DESACTIVAR con seguridad en método
    @PreAuthorize("hasRole('ADMIN') or @vehicleSecurity.esDeLaSevaLocalitzacio(authentication, #matricula)")
    @PostMapping("/{matricula}/desactivar")
    public String desactivarVehicle(@PathVariable String matricula) {

        Vehicle v = vehicleRepository.findById(matricula.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle no trobat"));

        v.setActiu(false);
        vehicleRepository.save(v);

        return "redirect:/vehicles"; // lista
    }

    // ACTIVAR con seguridad en método
    @PreAuthorize("hasRole('ADMIN') or @vehicleSecurity.esDeLaSevaLocalitzacio(authentication, #matricula)")
    @PostMapping("/{matricula}/activar")
    public String activarVehicle(@PathVariable String matricula) {

        Vehicle v = vehicleRepository.findById(matricula.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle no trobat"));

        v.setActiu(true);
        vehicleRepository.save(v);

        return "redirect:/vehicles";
    }
}
