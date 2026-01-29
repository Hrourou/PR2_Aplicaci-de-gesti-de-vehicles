/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.Reserva;
import copernic.cat.gestiovehicles.model.TipusVehicle;
import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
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
    private final VehicleRepository vehicleRepository;
    private final LocalitzacioRepository localitzacioRepository;

    public ReservaController(ReservaService reservaService, VehicleRepository vehicleRepository, LocalitzacioRepository localitzacioRepository) {
        this.reservaService = reservaService;
        this.vehicleRepository = vehicleRepository;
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
        model.addAttribute("preu", reservaService.calcularPreu(matricula, dataInici, dataFi));

        boolean actiu = vehicleRepository.findById(matricula)
                .map(Vehicle::isActiu)
                .orElse(false);

        model.addAttribute("actiu", actiu);

        return "reserva/confirmar";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam String matricula,
            @RequestParam LocalDate dataInici,
            @RequestParam LocalDate dataFi,
            Model model
    ) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName(); // QUIÉN HACE LA RESERVA

            reservaService.crearReserva(matricula, dataInici, dataFi, email);

            return "reserva/correcte";
        } catch (RuntimeException e) {

            model.addAttribute("matricula", matricula);
            model.addAttribute("dataInici", dataInici);
            model.addAttribute("dataFi", dataFi);
            model.addAttribute("preu", reservaService.calcularPreu(matricula, dataInici, dataFi));
            model.addAttribute("error", e.getMessage());

            boolean actiu = vehicleRepository.findById(matricula)
                    .map(Vehicle::isActiu)
                    .orElse(false);
            model.addAttribute("actiu", actiu);

            return "reserva/confirmar";
        }
    }
    @GetMapping("/consultar")
public String consultarReserves(
        @RequestParam(required = false) Long id,
        @RequestParam(required = false) String matricula,
        Model model
) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String email = auth.getName();

    model.addAttribute("reserves",
            reservaService.buscarReservesClient(email, id, matricula));

    return "reserva/consultar";
}   
    @PostMapping("/anular")
    public String anular(@RequestParam Long id) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        reservaService.anularReservaClient(id, email);

        return "redirect:/reserves/consultar";
    }


    // 

    @GetMapping("/agent")
    public String pantallaAgent(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String matricula,
            Model model
    ) {
        model.addAttribute("reserves",
                reservaService.buscarReservesAgent(id, email, matricula));

        return "reserva/agent";
    }

    @PostMapping("/agent/anular")
    public String anularAgent(
            @RequestParam Long id,
            @RequestParam String motiu,
            @RequestParam Double percentatge
    ) {
        reservaService.anularReservaAgent(id, motiu, percentatge);
        return "redirect:/reserves/agent";
    }
    @GetMapping("/notificacio/{id}")
    public String veureNotificacio(
            @PathVariable Long id,
            Model model
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Reserva r = reservaService.reservaCanceladaDelClient(id, email);

        model.addAttribute("reserva", r);

        return "reserva/notificacio";
    }
    


}