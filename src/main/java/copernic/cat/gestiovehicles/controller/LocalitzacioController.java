package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/localitzacions")
public class LocalitzacioController {

    private final LocalitzacioRepository repo;
    private final VehicleRepository vehicleRepository;

    public LocalitzacioController(LocalitzacioRepository repo, VehicleRepository vehicleRepository) {
        this.repo = repo;
        this.vehicleRepository = vehicleRepository;
    }

    // FORM NUEVA LOCALITZACIÓ
    @GetMapping("/nova")
    public String formNova(Model model) {
        model.addAttribute("localitzacio", new Localitzacio());
        return "localitzacio-form";
    }

    // GUARDAR LOCALITZACIÓ
    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("localitzacio") Localitzacio localitzacio,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            return "localitzacio-form";
        }

        // Normalizar campos (opcional pero recomendado)
        if (localitzacio.getCodiPostal() != null) {
            localitzacio.setCodiPostal(localitzacio.getCodiPostal().trim());
        }
        if (localitzacio.getEmailContacte() != null) {
            localitzacio.setEmailContacte(localitzacio.getEmailContacte().trim());
        }
        if (localitzacio.getTelefonContacte() != null) {
            localitzacio.setTelefonContacte(localitzacio.getTelefonContacte().trim());
        }

        // No validamos duplicado de codiPostal porque puede repetirse
        repo.save(localitzacio);

        // Vuelves a la lista de vehicles como querías
        return "redirect:/vehicles";
    }

    // ELIMINAR
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, Model model) {

        long vehiclesAssignats = vehicleRepository.countByLocalitzacio_Id(id);

        if (vehiclesAssignats > 0) {
            model.addAttribute("localitzacions", repo.findAll());
            model.addAttribute("errorDelete",
                    "No es pot eliminar: hi ha " + vehiclesAssignats + " vehicle(s) assignat(s).");
            return "localitzacio-list";
        }

        repo.deleteById(id);
        return "redirect:/localitzacions";
    }
}
