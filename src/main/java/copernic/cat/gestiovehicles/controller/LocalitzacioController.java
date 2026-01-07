package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/localitzacions")
public class LocalitzacioController {

    private final LocalitzacioRepository repo;

    public LocalitzacioController(LocalitzacioRepository repo) {
        this.repo = repo;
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
}
