package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.service.AgentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author HAMZA
 */

@Controller
@RequestMapping("/agents")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @GetMapping("/alta")
    public String formulariAlta(Model model) {
        model.addAttribute("agent", new Agent());
        return "agent/alta";
    }
    @GetMapping("/llista")
    public String llistarAgents(Model model) {
        model.addAttribute("agents", agentService.llistar());
        return "agent/llista";
    }
    @GetMapping("/eliminar/{id}")
    public String eliminarAgent(@PathVariable Long id) {
        agentService.eliminar(id);
        return "redirect:/agents/llista";
    }
    @GetMapping("/modificar/{id}")
    public String formulariModificar(@PathVariable Long id, Model model) {
        Agent agent = agentService.buscarPerId(id);
        model.addAttribute("agent", agent);
        return "agent/modificar";
}
    @PostMapping("/actualitzar")
    public String actualitzar(@ModelAttribute Agent agentForm) {

    // Cargar el agente de la BD
    Agent agentBD = agentService.buscarPerId(agentForm.getId());


    agentBD.setNom(agentForm.getNom());
    agentBD.setCognom(agentForm.getCognom());
    agentBD.setAdreca(agentForm.getAdreca());
    agentBD.setEmail(agentForm.getEmail());
    agentBD.setOficina(agentForm.getOficina());

    // Guardar el existente (UPDATE)
    agentService.guardar(agentBD);

    return "redirect:/agents/llista";
}




    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Agent agent) {

        // asignar el rol
        agent.setRol(Usuaris.Rol.AGENT);

        //  Guardar en BD
        agentService.guardar(agent);

        return "redirect:/agents/llista";
    }
        @GetMapping("/consultar/{id}")
    public String consultarAgent(@PathVariable Long id, Model model) {

        Agent agent = agentService.trobarPerId(id);

        if (agent == null) {
            return "redirect:/agents/llista";
        }

        model.addAttribute("agent", agent);
        return "agent/consultar";
    }

}
