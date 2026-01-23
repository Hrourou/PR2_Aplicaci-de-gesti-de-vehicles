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

import java.security.Principal;
import java.util.List;
import copernic.cat.gestiovehicles.repository.VehicleFotoRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

@Controller
@RequestMapping("/incidencies")
public class IncidenciaController {

    private static final Logger log
            = LoggerFactory.getLogger(IncidenciaController.class);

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

    @GetMapping("/crear")
    public String mostrarFormCrear(@RequestParam(value = "vehicleMatricula", required = false) String vehicleMatricula, Model model) {
        Incidencia incidencia = new Incidencia();
        if (vehicleMatricula != null) {
            vehicleRepository.findById(vehicleMatricula).ifPresent(incidencia::setVehicle);
        }
        try {
            if (incidencia.getLocalitzacio() != null) {
                incidencia.setLocalitzacio(incidencia.getLocalitzacio());
                incidencia.setLocalitzacioCodiPostal(incidencia.getLocalitzacio().getCodiPostal());
            }
        } catch (Exception ex) {
            // evitar fallos si Vehicle no tiene ese getter o está null
            log.debug("Vehicle no té localitzacio: {}", ex.getMessage());
        }
        model.addAttribute("incidencia", incidencia);
        model.addAttribute("vehicles", vehicleRepository.findAll());
        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        return "incidencia-form";
    }

    @PostMapping("/crear")
    public String crearIncidencia(
            @ModelAttribute Incidencia incidencia,
            BindingResult bindingResult,
            @RequestParam(value = "files", required = false) List<MultipartFile> files,
            Principal principal,
            Model model) {

        log.debug("➡️ POST /incidencies/crear");

        log.debug("Incidencia rebuda: {}", incidencia);

        if (bindingResult.hasErrors()) {
            log.error("❌ Errors de binding: {}", bindingResult.getAllErrors());
            model.addAttribute("vehicles", vehicleRepository.findAll());
            return "incidencia-form";
        }

        log.debug("Usuari autenticat: {}", principal != null ? principal.getName() : "NULL");

        if (principal == null) {
            log.error("❌ Principal NULL");
            model.addAttribute("vehicles", vehicleRepository.findAll());
            return "incidencia-form";
        }

        Usuaris usuari = usuariRepository.findByEmail(principal.getName());
        log.debug("Usuari trobat: {}", usuari);

        if (!(usuari instanceof Agent)) {
            log.error("❌ Usuari no és Agent: {}", usuari.getClass());
            model.addAttribute("vehicles", vehicleRepository.findAll());
            model.addAttribute("error", "Només els agents poden obrir incidències.");
            return "incidencia-form";
        }

        incidencia.setAgent((Agent) usuari);
        log.debug("Agent assignat");

        if (files != null) {
            log.debug("Fitxers rebuts: {}", files.size());
        } else {
            log.debug("Cap fitxer rebut");
        }

        try {
            log.debug("Cridant incidenciaService.abrirIncidencia()");
            incidenciaService.abrirIncidencia(incidencia, files);
            log.debug("✅ Incidència guardada correctament");
        } catch (Exception e) {
            log.error("🔥 ERROR guardant incidència", e);
            model.addAttribute("vehicles", vehicleRepository.findAll());
            model.addAttribute("error", e.getMessage());
            return "incidencia-form";
        }

        log.debug("Agent abans de guardar: {}", incidencia.getAgent());

        return "redirect:/incidencies/list";
    }

    @GetMapping("/list")
    public String llistarIncidencies(
            @RequestParam(value = "matricula", required = false) String matricula,
            @RequestParam(value = "localitzacio", required = false) String localitzacioCodiPostal,
            @RequestParam(value = "dni", required = false) String dniClient,
            @RequestParam(value = "estat", required = false) EstatIncidencia estat,
            Model model) {

        List<Incidencia> llista;
        if (matricula == null && localitzacioCodiPostal == null && dniClient == null && estat == null) {
            llista = incidenciaRepository.findAll();
        } else {
            llista = incidenciaService.filtrarIncidencies(matricula, localitzacioCodiPostal, dniClient, estat);
        }

        model.addAttribute("incidencies", llista);
        // Para mantener los valores en la vista (form)
        model.addAttribute("filterMatricula", matricula);
        model.addAttribute("filterLocalitzacio", localitzacioCodiPostal);
        model.addAttribute("filterDni", dniClient);
        model.addAttribute("filterEstat", estat);

        // Necesitarás las localitzacions para el select
        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        return "incidencia-list";
    }

    @PostMapping("/tancar/{id}")
    public String tancarIncidencia(
            @PathVariable Long id,
            @RequestParam(name = "costFinal", required = false) Double costFinal
    ) {
        incidenciaService.tancarIncidencia(id, costFinal);
        return "redirect:/incidencies/list";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormEditar(@PathVariable Long id, Model model) {

        Incidencia incidencia = incidenciaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Incidència no trobada"));
        incidencia.getFotos().size();
        if (incidencia.getEstat() == EstatIncidencia.TANCADA) {
            return "redirect:/incidencies/list";
        }

        model.addAttribute("incidencia", incidencia);
        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        return "incidencia-edit";
    }

    @PostMapping("/editar/{id}")
    public String modificarIncidencia(
            @PathVariable Long id,
            @ModelAttribute Incidencia incidencia,
            @RequestParam(value = "files", required = false) List<MultipartFile> files,
            Model model
    ) {

        try {
            incidenciaService.modificarIncidencia(id, incidencia, files);
        } catch (Exception e) {
            log.error("🔥 Error modificant incidència", e);
            model.addAttribute("incidencia", incidencia);
            return "incidencia-edit";
        }

        return "redirect:/incidencies/list";
    }

    @GetMapping("/consultar/{id}")
    public String consultarIncidencia(@PathVariable Long id, Model model) {

        // Buscamos la incidencia
        Incidencia incidencia = incidenciaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Incidència no trobada: " + id));

        // Pasamos el objeto a la vista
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
                .header(HttpHeaders.CONTENT_TYPE, foto.getContentType()) // "image/jpeg", "application/pdf", etc.
                .body(foto.getImageData());
    }

    @PostMapping("/foto/eliminar/{fotoId}")
    public String eliminarFoto(@PathVariable Long fotoId, @RequestParam Long incidenciaId) {
        try {
            incidenciaService.eliminarFotoDeIncidencia(incidenciaId, fotoId);
        } catch (Exception e) {
            log.error("Error eliminant foto {} de incidència {}", fotoId, incidenciaId, e);
            // Opcional: añadir flashMessage (RedirectAttributes) para mostrar error
        }
        return "redirect:/incidencies/editar/" + incidenciaId;
    }

}
