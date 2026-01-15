package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import copernic.cat.gestiovehicles.service.AgentService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/agents")
public class AgentController {

    private final AgentService agentService;
    private final LocalitzacioRepository localitzacioRepository;

    // Constructor amb injecció de dependències
    public AgentController(AgentService agentService,
            LocalitzacioRepository localitzacioRepository) {
        this.agentService = agentService;
        this.localitzacioRepository = localitzacioRepository;
    }

    /* 
       ALTA AGENT
     */
    @GetMapping("/alta")
    public String formulariAlta(Model model) {

        model.addAttribute("agent", new Agent());

        // totes les localitzacions per al select
        model.addAttribute("localitzacions", localitzacioRepository.findAll());

        return "agent/alta";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Agent agent,
            @RequestParam String localitzacioCodiPostal
    ) {
        // Assignar rol AGENT
        agent.setRol(Usuaris.Rol.AGENT);

        // Buscar la localitzacio seleccionada
        Localitzacio loc = localitzacioRepository.findById(localitzacioCodiPostal)
                .orElseThrow(() -> new IllegalArgumentException("Localització no trobada"));

        // Assignar localització a l'agent
        agent.setLocalitzacio(loc);

        // Guardar agent
        agentService.guardar(agent);

        return "redirect:/agents/llista";
    }

    /* 
       LLISTAR AGENTS
     */
    @GetMapping("/llista")
    public String llistarAgents(Model model) {

        model.addAttribute("agents", agentService.llistar());
        return "agent/llista";
    }

    /* 
       ELIMINAR AGENT
     */
    @GetMapping("/eliminar/{id}")
    public String eliminarAgent(@PathVariable Long id) {

        agentService.eliminar(id);
        return "redirect:/agents/llista";
    }

    /* 
       MODIFICAR AGENT
     */
    @GetMapping("/modificar/{id}")
    public String formulariModificar(@PathVariable Long id, Model model) {
    Agent agent = agentService.buscarPerId(id);
    model.addAttribute("agent", agent);
    model.addAttribute("localitzacions", localitzacioRepository.findAll());
    
    
    if (agent.getLocalitzacio() != null) {
        model.addAttribute("selectedLocalitzacioId",
                agent.getLocalitzacio().getCodiPostal()); 
    } else {
        model.addAttribute("selectedLocalitzacioId", "");
    }
    
    return "agent/modificar";
}

    @PostMapping("/actualitzar")
    public String actualitzar(
            @ModelAttribute Agent agentForm,
            @RequestParam String localitzacioCodiPostal
    ) {
        // Carregar agent existent de la BD
        Agent agentBD = agentService.buscarPerId(agentForm.getId());

        // Actualitzar camps editables
        agentBD.setNom(agentForm.getNom());
        agentBD.setCognom(agentForm.getCognom());
        agentBD.setAdreca(agentForm.getAdreca());
        agentBD.setDni(agentForm.getDni());
        agentBD.setEmail(agentForm.getEmail());

        // Actualitzar localitzacio
        Localitzacio loc = localitzacioRepository.findById(localitzacioCodiPostal)
                .orElseThrow(() -> new IllegalArgumentException("Localització no trobada"));

        agentBD.setLocalitzacio(loc);

        // Guardar canvis
        agentService.guardar(agentBD);

        return "redirect:/agents/llista";
    }

    /* 
     CONSULTAR AGENT
     */
    @GetMapping("/consultar/{id}")
    public String consultarAgent(@PathVariable Long id, Model model) {

        Agent agent = agentService.trobarPerId(id);

        if (agent == null) {
            return "redirect:/agents/llista";
        }

        model.addAttribute("agent", agent);
        return "agent/consultar";
    }

    /* 
     CERCAR AGENT PER DNI
     */
    @GetMapping("/llista/cercar")
    public String cercarPerDni(
            @RequestParam String dni,
            Model model
    ) {
        Agent agent = agentService.buscarPerDni(dni);

        if (agent == null) {
            model.addAttribute("agents", agentService.llistar());
            model.addAttribute("error", "No s'ha trobat cap agent amb aquest DNI");
            return "agent/llista";
        }

        model.addAttribute("agents", List.of(agent)); // solo 1 resultado
        return "agent/llista";
    }

}
