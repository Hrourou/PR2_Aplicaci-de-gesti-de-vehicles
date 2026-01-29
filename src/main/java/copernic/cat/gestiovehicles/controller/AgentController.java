package copernic.cat.gestiovehicles.controller;

import com.mongodb.client.gridfs.model.GridFSFile;
import copernic.cat.gestiovehicles.dto.LliuramentReservaDto;
import copernic.cat.gestiovehicles.dto.RetornReservaDto;
import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.EstatReserva;
import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.model.Reserva;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import copernic.cat.gestiovehicles.repository.ReservaRepository;
import copernic.cat.gestiovehicles.service.AgentService;
import copernic.cat.gestiovehicles.service.LliuramentFotoService;
import copernic.cat.gestiovehicles.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/agents")
public class AgentController {

    private final AgentService agentService;
    private final LocalitzacioRepository localitzacioRepository;
    private final ReservaRepository reservaRepository;
    private final ReservaService reservaService;
    private final LliuramentFotoService lliuramentFotoService;

    //dependencias
    public AgentController(AgentService agentService,
            LocalitzacioRepository localitzacioRepository, ReservaRepository reservaRepository,
            ReservaService reservaService,
            LliuramentFotoService lliuramentFotoService) {
        this.agentService = agentService;
        this.localitzacioRepository = localitzacioRepository;
        this.reservaRepository = reservaRepository;
        this.reservaService = reservaService;
        this.lliuramentFotoService = lliuramentFotoService;

    }

    // ====== ALTA (FORMULARIO) ======
    @GetMapping("/alta")
    public String formulariAlta(Model model) {
        model.addAttribute("agent", new Agent());
        return "agent/alta";
    }

    // ====== ALTA (GUARDAR) ======
    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("agent") Agent agent,
            BindingResult result,
            Model model
    ) {

        if (agent.getDni() != null) {
            agent.setDni(agent.getDni().trim().toUpperCase());
        }

        agent.setRol(Usuaris.Rol.AGENT);
        agent.setLocalitzacio(null);

        if (result.hasErrors()) {
            model.addAttribute("agent", agent);
            return "agent/alta";
        }

        try {
            agentService.crear(agent);

        } catch (IllegalArgumentException e) {
            switch (e.getMessage()) {
                case "dni_existe" ->
                    result.rejectValue("dni", "dni.exists", "Aquest DNI ja existeix");

                case "email_existe" ->
                    result.rejectValue("email", "email.exists", "Aquest email ja existeix");

                case "password_corta" ->
                    result.rejectValue("password", "password.short",
                            "La contrasenya ha de tenir mínim 8 caràcters");
            }
            model.addAttribute("agent", agent);
            return "agent/alta";
        }

        return "redirect:/agents/llista";
    }

    // ====== LISTA ======
    @GetMapping("/llista")
    public String llistarAgents(Model model) {
        model.addAttribute("agents", agentService.llistarAgents());
        return "agent/llista";
    }

    // ====== ELIMINAR (POST) ======
    @PostMapping("/eliminar/{dni}")
    public String eliminarAgent(@PathVariable String dni, Model model) {
        try {
            agentService.eliminar(dni.trim().toUpperCase());
        } catch (IllegalStateException e) {
            return "redirect:/agents/llista?error=localitzacio";
        }
        return "redirect:/agents/llista";
    }

    // ====== MODIFICAR ======
    @GetMapping("/modificar/{dni}")
    public String formulariModificar(@PathVariable String dni, Model model) {
        Agent agent = agentService.trobarPerDni(dni.trim().toUpperCase());
        if (agent == null) {
            return "redirect:/agents/llista";
        }

        model.addAttribute("agent", agent);
        return "agent/modificar";
    }

    // ====== ACTUALITZAR ======
    @PostMapping("/actualitzar")
    public String actualitzar(
            @ModelAttribute Agent agentForm,
            BindingResult result,
            Model model
    ) {

        String dni = agentForm.getDni() == null
                ? null
                : agentForm.getDni().trim().toUpperCase();

        if (dni == null || dni.isBlank()) {
            return "redirect:/agents/llista";
        }

        Agent agentBD = agentService.trobarPerDni(dni);
        if (agentBD == null) {
            return "redirect:/agents/llista";
        }

        //  EMAIL DUPLICADO (solo si cambia)
        if (agentService.existeEmailDeOtro(agentForm.getEmail(), dni)) {

            result.rejectValue("email", "email.exists", "Aquest email ja existeix");
            model.addAttribute("agent", agentForm);
            return "agent/modificar";
        }

        //  PASSWORD opcional
        if (agentForm.getPassword() != null && !agentForm.getPassword().isBlank()) {
            if (agentForm.getPassword().length() < 8) {
                result.rejectValue("password", "password.short",
                        "La contrasenya ha de tenir mínim 8 caràcters");
                model.addAttribute("agent", agentForm);
                return "agent/modificar";
            }

            agentBD.setPassword(agentService.encodePassword(agentForm.getPassword()));
        }

        // Campos editables
        agentBD.setNom(agentForm.getNom());
        agentBD.setCognom(agentForm.getCognom());
        agentBD.setAdreca(agentForm.getAdreca());
        agentBD.setEmail(agentForm.getEmail());

        agentService.actualitzar(agentBD);

        return "redirect:/agents/llista";
    }

    // ====== CONSULTAR ======
    @GetMapping("/consultar/{dni}")
    public String consultarAgent(@PathVariable String dni, Model model) {
        Agent agent = agentService.trobarPerDni(dni.trim().toUpperCase());
        if (agent == null) {
            return "redirect:/agents/llista";
        }

        model.addAttribute("agent", agent);
        return "agent/consultar";
    }

    // ====== CERCAR ======
    @GetMapping("/llista/cercar")
    public String cercarPerDni(@RequestParam String dni, Model model) {
        String dniNorm = (dni == null) ? "" : dni.trim().toUpperCase();
        Agent agent = agentService.trobarPerDni(dniNorm);

        if (agent == null) {
            model.addAttribute("agents", agentService.llistarAgents());
            model.addAttribute("error", "No s'ha trobat cap agent amb aquest DNI");
            return "agent/llista";
        }

        model.addAttribute("agents", List.of(agent));
        return "agent/llista";
    }

    @GetMapping("/lliurament")
    public String pantallaCerca() {
        return "reserva/lliurament-buscar";
    }

    @GetMapping("/lliurament/resultats")
    public String resultats(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String email,
            Model model
    ) {
        List<Reserva> reserves;

        if (id != null) {
            reserves = reservaRepository.findById(id).map(List::of).orElse(List.of());
        } else if (email != null && !email.isBlank()) {
            reserves = reservaRepository.findByClient_EmailIgnoreCase(email.trim());
        } else {
            reserves = List.of();
        }

        model.addAttribute("reserves", reserves);
        model.addAttribute("id", id);
        model.addAttribute("email", email);

        return "reserva/lliurament-llista";
    }

    @GetMapping("/reserves/{id}/lliurar")
    @PreAuthorize("hasRole('ADMIN') or @vehicleSecurity.reservaEsDeLaSevaLocalitzacio(authentication, #id)")
    public String formLliurar(@PathVariable Long id, Model model) {
        Reserva r = reservaRepository.findById(id).orElseThrow();

        LliuramentReservaDto dto = new LliuramentReservaDto();
        dto.setDataHora(java.time.LocalDateTime.now());

        model.addAttribute("reserva", r);
        model.addAttribute("dto", dto);
        model.addAttribute("minDataHora", java.time.LocalDateTime.now().withSecond(0).withNano(0));

        return "reserva/lliurament-form";
    }

    @PostMapping("/reserves/{id}/lliurar")
    @PreAuthorize("hasRole('ADMIN') or @vehicleSecurity.reservaEsDeLaSevaLocalitzacio(authentication, #id)")
    public String guardarLliurament(
            @PathVariable Long id,
            @Valid @ModelAttribute("dto") LliuramentReservaDto dto,
            BindingResult result,
            @RequestParam(value = "fotos", required = false) MultipartFile[] fotos,
            Model model
    ) {
        Reserva r = reservaRepository.findById(id).orElseThrow();

        // Si hay errores del DTO
        if (result.hasErrors()) {
            model.addAttribute("reserva", r);
            model.addAttribute("minDataHora", java.time.LocalDateTime.now().withSecond(0).withNano(0));
            return "reserva/lliurament-form";
        }



        reservaService.lliurarReserva(id, dto, fotos);

        return "redirect:/agents/lliurament?ok";
    }

    @GetMapping("/retorn")
    public String pantallaCercaRetorn() {
        return "reserva/retorn-buscar";
    }

    @GetMapping("/retorn/resultats")
    public String resultatsRetorn(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String matricula,
            Model model
    ) {
        List<Reserva> reserves;

        if (id != null) {
            reserves = reservaRepository.findById(id).map(List::of).orElse(List.of());
        } else if (email != null && !email.isBlank()) {
            reserves = reservaRepository.findByClient_EmailIgnoreCase(email.trim());
        } else if (matricula != null && !matricula.isBlank()) {
            reserves = reservaRepository.findByVehicle_MatriculaIgnoreCase(matricula.trim().toUpperCase());
        } else {
            reserves = List.of();
        }

        model.addAttribute("reserves", reserves);
        model.addAttribute("id", id);
        model.addAttribute("email", email);
        model.addAttribute("matricula", matricula);

        return "reserva/retorn-llista";
    }

    @GetMapping("/reserves/{id}/retornar")
    @PreAuthorize("hasRole('ADMIN') or @vehicleSecurity.reservaEsDeLaSevaLocalitzacio(authentication, #id)")
    public String formRetornar(@PathVariable Long id, Model model) {
        Reserva r = reservaRepository.findById(id).orElseThrow();

        if (r.getEstat() != EstatReserva.LLIURADA) {
            // si quieres, manda a lista con error
            return "redirect:/agents/retorn?error=estat";
        }

        RetornReservaDto dto = new RetornReservaDto();
        dto.setDataHoraRetorn(java.time.LocalDateTime.now());

        model.addAttribute("reserva", r);
        model.addAttribute("dto", dto);
        model.addAttribute("minDataHora", java.time.LocalDateTime.now());
        model.addAttribute("maxDataHora", java.time.LocalDateTime.of(2060, 12, 31, 23, 59));
        return "reserva/retorn-form";
    }

    @PostMapping("/reserves/{id}/retornar")
    @PreAuthorize("hasRole('ADMIN') or @vehicleSecurity.reservaEsDeLaSevaLocalitzacio(authentication, #id)")
    public String guardarRetornar(
            @PathVariable Long id,
            @Valid @ModelAttribute("dto") RetornReservaDto dto,
            BindingResult result,
            Model model
    ) {
        Reserva r = reservaRepository.findById(id).orElseThrow();

        // validación extra: no > 2060
        if (dto.getDataHoraRetorn() != null && dto.getDataHoraRetorn().getYear() > 2060) {
            result.rejectValue("dataHoraRetorn", "invalid", "La data no pot ser superior a l'any 2060");
        }

        // validación extra: no pasado
        if (dto.getDataHoraRetorn() != null && dto.getDataHoraRetorn().isBefore(java.time.LocalDateTime.now())) {
            result.rejectValue("dataHoraRetorn", "invalid", "La data/hora no pot ser en el passat");
        }

        // si hay desperfectos, la descripción debe venir
        if (dto.isTeDesperfectes() && (dto.getDescripcioDesperfectes() == null || dto.getDescripcioDesperfectes().isBlank())) {
            result.rejectValue("descripcioDesperfectes", "invalid", "Has d'indicar la descripció dels desperfectes");
        }

        if (result.hasErrors()) {
            model.addAttribute("reserva", r);
            model.addAttribute("minDataHora", java.time.LocalDateTime.now());
            model.addAttribute("maxDataHora", java.time.LocalDateTime.of(2060, 12, 31, 23, 59));
            return "reserva/retorn-form";
        }

        reservaService.retornarReserva(id, dto);

        return "redirect:/agents/retorn?ok";
    }

    @GetMapping("/reserves/foto-lliurament/{fotoId}")
    @ResponseBody
    public ResponseEntity<Resource> veureFotoLliurament(@PathVariable String fotoId) {
        GridFSFile file;
        try {
            file = lliuramentFotoService.trobarFitxerPerId(fotoId);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }

        if (file == null) {
            return ResponseEntity.notFound().build();
        }

        Resource res = lliuramentFotoService.obtenirResource(file);
        String contentType = lliuramentFotoService.obtenirContentType(file);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(res);
    }

}
