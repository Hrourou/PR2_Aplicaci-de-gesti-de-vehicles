/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.Reserva;
import copernic.cat.gestiovehicles.service.ReservaService;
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

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    // Formulario de alta reserva
    @GetMapping("/alta")
    public String formulariAlta(Model model) {
        model.addAttribute("reserva", new Reserva());
        return "reserva/alta";
    }

    // Guardar reserva
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Reserva reserva) {
        reservaService.guardar(reserva);
        return "redirect:/reserves/llista";
    }

    // Listar reservas
    @GetMapping("/llista")
    public String llistar(Model model) {
        model.addAttribute("reserves", reservaService.llistarActives());
        return "reserva/llista";
    }

    // Anular reserva
    @GetMapping("/anular/{id}")
    public String anular(@PathVariable Long id) {
        reservaService.anular(id);
        return "redirect:/reserves/llista";
    }
    // Listar reservas canceladas
@GetMapping("/cancelades")
public String llistarCancelades(Model model) {
    model.addAttribute("reserves", reservaService.llistarCancelades());
    return "reserva/cancelades";
}

// Reactivar reserva
@GetMapping("/reactivar/{id}")
public String reactivar(@PathVariable Long id) {
    reservaService.reactivar(id);
    return "redirect:/reserves/cancelades";
}

}
