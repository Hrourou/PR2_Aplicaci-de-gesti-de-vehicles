package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.repository.AgentRepository;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/localitzacions")
public class LocalitzacioController {

    private final LocalitzacioRepository localitzacioRepository;
    private final VehicleRepository vehicleRepository;
    private final AgentRepository agentRepository;

    public LocalitzacioController(LocalitzacioRepository localitzacioRepository,
            VehicleRepository vehicleRepository,
            AgentRepository agentRepository) {
        this.localitzacioRepository = localitzacioRepository;
        this.vehicleRepository = vehicleRepository;
        this.agentRepository = agentRepository;
    }

    // LISTA
    @GetMapping
    public String llista(Model model) {
        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        return "localitzacio-list";
    }

    // FORM NUEVA
    @GetMapping("/nova")
    public String formNova(Model model) {
        model.addAttribute("localitzacio", new Localitzacio());
        model.addAttribute("mode", "create");
        model.addAttribute("agentsDisponibles", agentRepository.findByLocalitzacioIsNull());
        model.addAttribute("agentSeleccionat", ""); // ✅ para el select
        return "localitzacio-form";
    }

    // GUARDAR (crear)
    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("localitzacio") Localitzacio localitzacio,
            BindingResult result,
            @RequestParam("agentDni") String agentDni,
            Model model
    ) {
        if (agentDni == null || agentDni.isBlank()) {
            result.rejectValue("agentAssignat", "NotNull", "Has de seleccionar un agent");
        }

        if (result.hasErrors()) {
            model.addAttribute("mode", "create");
            model.addAttribute("agentsDisponibles", agentRepository.findByLocalitzacioIsNull());
            model.addAttribute("agentSeleccionat", agentDni);
            return "localitzacio-form";
        }

        // evita binding estrany
        localitzacio.setAgentAssignat(null);

        Agent agent = agentRepository.findById(agentDni)
                .orElseThrow(() -> new IllegalArgumentException("Agent no trobat: " + agentDni));

        if (agent.getLocalitzacio() != null) {
            model.addAttribute("mode", "create");
            model.addAttribute("agentsDisponibles", agentRepository.findByLocalitzacioIsNull());
            model.addAttribute("agentSeleccionat", agentDni);
            model.addAttribute("errorAgent", "Aquest agent ja té una localització assignada");
            return "localitzacio-form";
        }

        localitzacio.setAgentAssignat(agent);

        Localitzacio guardada = localitzacioRepository.save(localitzacio);

        // opcional
        agent.setLocalitzacio(guardada);

        return "redirect:/localitzacions";
    }

    // FORM EDITAR
    @GetMapping("/{codiPostal}/editar")
    public String formEditar(@PathVariable String codiPostal, Model model) {
        Localitzacio loc = localitzacioRepository.findById(codiPostal).orElseThrow();

        List<Agent> agents = new ArrayList<>(agentRepository.findByLocalitzacioIsNull());

        // añadir el asignado actual para que aparezca seleccionado
        if (loc.getAgentAssignat() != null
                && agents.stream().noneMatch(a -> a.getDni().equals(loc.getAgentAssignat().getDni()))) {
            agents.add(0, loc.getAgentAssignat());
        }

        model.addAttribute("localitzacio", loc);
        model.addAttribute("mode", "edit");
        model.addAttribute("agentsDisponibles", agents);

        // para seleccionar por defecto en el <select>
        model.addAttribute("agentSeleccionat",
                loc.getAgentAssignat() != null ? loc.getAgentAssignat().getDni() : "");

        return "localitzacio-form";
    }

    // GUARDAR EDICIÓN (ahora también cambia agente)
    @PostMapping("/{codiPostal}/editar")
    public String guardarEdicio(
            @PathVariable String codiPostal,
            @Valid @ModelAttribute("localitzacio") Localitzacio formLoc,
            BindingResult result,
            @RequestParam("agentDni") String agentDni,
            Model model
    ) {
        Localitzacio loc = localitzacioRepository.findById(codiPostal)
                .orElseThrow(() -> new IllegalArgumentException("Localització no trobada"));

        // Validación: agente obligatorio
        if (agentDni == null || agentDni.isBlank()) {
            result.rejectValue("agentAssignat", "NotNull", "Has de seleccionar un agent");
        }

        if (result.hasErrors()) {
            // Recargar lista de agentes disponibles + incluir el actual
            List<Agent> agents = new ArrayList<>(agentRepository.findByLocalitzacioIsNull());
            if (loc.getAgentAssignat() != null
                    && agents.stream().noneMatch(a -> a.getDni().equals(loc.getAgentAssignat().getDni()))) {
                agents.add(0, loc.getAgentAssignat());
            }

            model.addAttribute("mode", "edit");
            model.addAttribute("agentsDisponibles", agents);
            model.addAttribute("agentSeleccionat", loc.getAgentAssignat() != null ? loc.getAgentAssignat().getDni() : "");
            return "localitzacio-form";
        }

        // Actualizar campos normales
        loc.setNom(formLoc.getNom());
        loc.setAdreca(formLoc.getAdreca());
        loc.setCiutat(formLoc.getCiutat());
        loc.setTelefonContacte(formLoc.getTelefonContacte());
        loc.setEmailContacte(formLoc.getEmailContacte());
        loc.setCapacitatVehicles(formLoc.getCapacitatVehicles());
        loc.setObservacions(formLoc.getObservacions());

        // Cambiar agente (si cambia)
        Agent nouAgent = agentRepository.findById(agentDni).orElseThrow();

        String agentActualDni = (loc.getAgentAssignat() != null) ? loc.getAgentAssignat().getDni() : null;
        boolean cambiaAgent = agentActualDni == null || !agentActualDni.equals(nouAgent.getDni());

        if (cambiaAgent) {
            // seguridad: no asignar un agente que ya tenga otra localización
            if (nouAgent.getLocalitzacio() != null) {
                List<Agent> agents = new ArrayList<>(agentRepository.findByLocalitzacioIsNull());
                if (loc.getAgentAssignat() != null
                        && agents.stream().noneMatch(a -> a.getDni().equals(loc.getAgentAssignat().getDni()))) {
                    agents.add(0, loc.getAgentAssignat());
                }

                model.addAttribute("mode", "edit");
                model.addAttribute("agentsDisponibles", agents);
                model.addAttribute("agentSeleccionat", agentActualDni);
                model.addAttribute("errorAgent", "Aquest agent ja té una localització assignada");
                return "localitzacio-form";
            }

            loc.setAgentAssignat(nouAgent);
        }

        localitzacioRepository.save(loc);
        return "redirect:/localitzacions";
    }

    // DETALLE
    @GetMapping("/{codiPostal}")
    public String veureDetall(@PathVariable String codiPostal, Model model) {
        Localitzacio loc = localitzacioRepository.findById(codiPostal)
                .orElseThrow(() -> new IllegalArgumentException("Localització no trobada"));

        long vehiclesAssignats = vehicleRepository.countByLocalitzacio_CodiPostal(codiPostal);

        model.addAttribute("localitzacio", loc);
        model.addAttribute("vehiclesAssignats", vehiclesAssignats);
        return "localitzacio-detail";
    }

    // ELIMINAR
    @PostMapping("/{codiPostal}/eliminar")
        public String eliminar(@PathVariable String codiPostal) {

            Localitzacio loc = localitzacioRepository.findById(codiPostal)
                    .orElseThrow();

            // 🔥 romper relación con agente
            if (loc.getAgentAssignat() != null) {
                Agent agent = loc.getAgentAssignat();
                agent.setLocalitzacio(null);
                loc.setAgentAssignat(null);
                agentRepository.save(agent);
            }

            // 🔥 comprobar vehículos
            long vehiclesAssignats = vehicleRepository.countByLocalitzacio_CodiPostal(codiPostal);
            if (vehiclesAssignats > 0) {
                return "redirect:/localitzacions?error=vehicles";
            }

            localitzacioRepository.delete(loc);
            return "redirect:/localitzacions";
        }

}
