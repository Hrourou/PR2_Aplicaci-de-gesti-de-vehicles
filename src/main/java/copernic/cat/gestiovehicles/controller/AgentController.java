package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.dto.LliuramentReservaDto;
import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.model.Reserva;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import copernic.cat.gestiovehicles.repository.ReservaRepository;
import copernic.cat.gestiovehicles.service.AgentService;
import copernic.cat.gestiovehicles.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/agents")
public class AgentController {

    private final AgentService agentService;
    private final LocalitzacioRepository localitzacioRepository;
    private final ReservaRepository reservaRepository;
    private final ReservaService reservaService;

    public AgentController(AgentService agentService,
            LocalitzacioRepository localitzacioRepository, ReservaRepository reservaRepository,
            ReservaService reservaService) {
        this.agentService = agentService;
        this.localitzacioRepository = localitzacioRepository;
        this.reservaRepository = reservaRepository;
        this.reservaService = reservaService;
    }

    // ====== ALTA ======
    @GetMapping("/alta")
    public String formulariAlta(Model model) {
        model.addAttribute("agent", new Agent());
        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        return "agent/alta";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Agent agent,
            @RequestParam String localitzacioCodiPostal) {

        // Normalizar PK
        if (agent.getDni() != null) {
            agent.setDni(agent.getDni().trim().toUpperCase());
        }

        // Rol fijo
        agent.setRol(Usuaris.Rol.AGENT);

        // Localització
        Localitzacio loc = localitzacioRepository.findById(localitzacioCodiPostal)
                .orElseThrow(() -> new IllegalArgumentException("Localització no trobada"));
        agent.setLocalitzacio(loc);

        // Guardar (el service fuerza enabled/estat)
        agentService.guardar(agent);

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
    public String eliminarAgent(@PathVariable String dni) {
        agentService.eliminar(dni.trim().toUpperCase());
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
        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        return "agent/modificar";
    }

    // ====== ACTUALITZAR ======
    @PostMapping("/actualitzar")
    public String actualitzar(@ModelAttribute Agent agentForm,
            @RequestParam String localitzacioCodiPostal) {

        // OJO: el dni debe venir (hidden o readonly en el form)
        String dni = (agentForm.getDni() == null) ? null : agentForm.getDni().trim().toUpperCase();
        if (dni == null || dni.isBlank()) {
            return "redirect:/agents/llista";
        }

        Agent agentBD = agentService.trobarPerDni(dni);
        if (agentBD == null) {
            return "redirect:/agents/llista";
        }

        // Campos editables (NO tocar dni)
        agentBD.setNom(agentForm.getNom());
        agentBD.setCognom(agentForm.getCognom());
        agentBD.setAdreca(agentForm.getAdreca());
        agentBD.setEmail(agentForm.getEmail());

        Localitzacio loc = localitzacioRepository.findById(localitzacioCodiPostal)
                .orElseThrow(() -> new IllegalArgumentException("Localització no trobada"));
        agentBD.setLocalitzacio(loc);

        // Guardar (service mantiene rol/estat/enabled)
        agentService.guardar(agentBD);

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
    public String guardarLliurament(
            @PathVariable Long id,
            @Valid @ModelAttribute("dto") LliuramentReservaDto dto,
            BindingResult result,
            @RequestParam(value = "fotos", required = false) MultipartFile[] fotos,
            Model model
    ) {
        Reserva r = reservaRepository.findById(id).orElseThrow();

        if (result.hasErrors()) {
            model.addAttribute("reserva", r);
            return "reserva/lliurament-form";
        }

        reservaService.lliurarReserva(id, dto, fotos);

        return "redirect:/agents/lliurament?ok";
    }
}
