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
        model.addAttribute("mode", "create");
        return "localitzacio-form";
    }

    // GUARDAR (crear)
    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("localitzacio") Localitzacio localitzacio,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("mode", "create");
            return "localitzacio-form";
        }

        
        if (repo.existsById(localitzacio.getCodiPostal())) {
            model.addAttribute("mode", "create");
            model.addAttribute("errorCodiPostal", "Aquest codi postal ja existeix");
            return "localitzacio-form";
        }

        repo.save(localitzacio);
        return "redirect:/localitzacions";
    }

    // FORM EDITAR
    @GetMapping("/{codiPostal}/editar")
    public String formEditar(@PathVariable String codiPostal, Model model) {
        Localitzacio loc = repo.findById(codiPostal)
                .orElseThrow(() -> new IllegalArgumentException("Localització no trobada"));

        model.addAttribute("localitzacio", loc);
        model.addAttribute("mode", "edit");
        return "localitzacio-form";
    }

    // GUARDAR EDICIÓN
    @PostMapping("/{codiPostal}/editar")
    public String guardarEdicio(
            @PathVariable String codiPostal,
            @Valid @ModelAttribute("localitzacio") Localitzacio formLoc,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("mode", "edit");
            return "localitzacio-form";
        }

        Localitzacio loc = repo.findById(codiPostal)
                .orElseThrow(() -> new IllegalArgumentException("Localització no trobada"));

        // NO cambiar PK (codiPostal) en edición
        loc.setNom(formLoc.getNom());
        loc.setAdreca(formLoc.getAdreca());
        loc.setCiutat(formLoc.getCiutat());
        loc.setTelefonContacte(formLoc.getTelefonContacte());
        loc.setEmailContacte(formLoc.getEmailContacte());
        loc.setCapacitatVehicles(formLoc.getCapacitatVehicles());
        loc.setObservacions(formLoc.getObservacions());

        repo.save(loc);
        return "redirect:/localitzacions";
    }

    // DETALLE
    @GetMapping("/{codiPostal}")
    public String veureDetall(@PathVariable String codiPostal, Model model) {
        Localitzacio loc = repo.findById(codiPostal)
                .orElseThrow(() -> new IllegalArgumentException("Localització no trobada"));

        long vehiclesAssignats = vehicleRepository.countByLocalitzacio_CodiPostal(codiPostal);

        model.addAttribute("localitzacio", loc);
        model.addAttribute("vehiclesAssignats", vehiclesAssignats);
        return "localitzacio-detail";
    }

    // ELIMINAR
    @PostMapping("/{codiPostal}/eliminar")
    public String eliminar(@PathVariable String codiPostal, Model model) {

        long vehiclesAssignats = vehicleRepository.countByLocalitzacio_CodiPostal(codiPostal);

        if (vehiclesAssignats > 0) {
            model.addAttribute("localitzacions", repo.findAll());
            model.addAttribute("errorDelete",
                    "No es pot eliminar: hi ha " + vehiclesAssignats + " vehicle(s) assignat(s). "
                    + "Has de moure/eliminar els vehicles abans");
            return "localitzacio-list";
        }

        repo.deleteById(codiPostal);
        return "redirect:/localitzacions";
    }
}
