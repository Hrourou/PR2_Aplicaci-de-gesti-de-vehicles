package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import copernic.cat.gestiovehicles.service.AgentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/agents")
public class AgentController {

    private final AgentService agentService;
    private final LocalitzacioRepository localitzacioRepository;

    public AgentController(AgentService agentService,
            LocalitzacioRepository localitzacioRepository) {
        this.agentService = agentService;
        this.localitzacioRepository = localitzacioRepository;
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
}
