/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.Reserva;
import copernic.cat.gestiovehicles.model.TipusVehicle;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;

import copernic.cat.gestiovehicles.service.ReservaService;
import java.time.LocalDate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
/**
 *
 * @author HAMZA
 */
@Controller
@RequestMapping("/reserves")
public class ReservaController {

    private final ReservaService reservaService;
    private final LocalitzacioRepository localitzacioRepository;

    public ReservaController(
            ReservaService reservaService,
            LocalitzacioRepository localitzacioRepository
    ) {
        this.reservaService = reservaService;
        this.localitzacioRepository = localitzacioRepository;
    }

    @GetMapping("/alta")
    public String altaReserva() {
        return "reserva/alta";
    }

    @GetMapping("/vehicles")
    public String vehiclesDisponibles(
            @RequestParam LocalDate dataInici,
            @RequestParam LocalDate dataFi,
            @RequestParam(required = false) String tipus,
            @RequestParam(required = false) String codiPostal,
            Model model
    ) {
        model.addAttribute("vehicles",
                reservaService.vehiclesDisponibles(dataInici, dataFi, tipus, codiPostal));

        model.addAttribute("dataInici", dataInici);
        model.addAttribute("dataFi", dataFi);

        model.addAttribute("tipusSeleccionat", tipus);
        model.addAttribute("codiPostalSeleccionat", codiPostal);

        model.addAttribute("tipusVehicles", TipusVehicle.values());
        model.addAttribute("localitzacions", localitzacioRepository.findAll());

        return "reserva/vehicles";
    }

    @GetMapping("/confirmar")
    public String confirmar(
            @RequestParam String matricula,
            @RequestParam LocalDate dataInici,
            @RequestParam LocalDate dataFi,
            Model model
    ) {
        model.addAttribute("matricula", matricula);
        model.addAttribute("dataInici", dataInici);
        model.addAttribute("dataFi", dataFi);
        model.addAttribute("preu",
                reservaService.calcularPreu(matricula, dataInici, dataFi));
        return "reserva/confirmar";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam String matricula,
            @RequestParam LocalDate dataInici,
            @RequestParam LocalDate dataFi
    ) {
        reservaService.crearReserva(matricula, dataInici, dataFi);
        return "reserva/correcte";
    }

    @GetMapping("/consultar")
    public String consultarReserves(Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        model.addAttribute("reserves",
                reservaService.reservesDelClient(email));

        return "reserva/consultar";
    }

    @PostMapping("/anular")
    public String anular(@RequestParam Long id) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        reservaService.anularReserva(id, email);

        return "redirect:/reserves/consultar";
    }
}
