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

    // LISTA
    @GetMapping
    public String llista(Model model) {
        model.addAttribute("localitzacions", repo.findAll());
        return "localitzacio-list";
    }

    // FORM NUEVA
    @GetMapping("/nova")
    public String formNova(Model model) {
        model.addAttribute("localitzacio", new Localitzacio());
        return "localitzacio-form";
    }

    // GUARDAR
    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("localitzacio") Localitzacio localitzacio,
            BindingResult result
    ) {
        if (result.hasErrors()) {
            return "localitzacio-form";
        }

        repo.save(localitzacio);
        return "redirect:/localitzacions";
    }
    // ELIMINAR

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, Model model) {

        long vehiclesAssignats = vehicleRepository.countByLocalitzacio_Id(id);

        if (vehiclesAssignats > 0) {
            model.addAttribute("localitzacions", repo.findAll());
            model.addAttribute("errorDelete",
                    "No es pot eliminar: hi ha " + vehiclesAssignats + " vehicle(s) assignat(s). "
                            + "Has de moure/eliminar els vehicles abans");
            return "localitzacio-list";
        }

        repo.deleteById(id);
        return "redirect:/localitzacions";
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
