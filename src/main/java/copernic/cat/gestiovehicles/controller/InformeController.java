/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.mongo.HistoricIncidencia;
import copernic.cat.gestiovehicles.repository.ClientRepository;
import copernic.cat.gestiovehicles.repository.HistoricIncidenciaRepository;
import copernic.cat.gestiovehicles.service.InformeReservesService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 *
 * @author orjon
 */
@Controller
@RequestMapping("/informes")
public class InformeController {

    private final HistoricIncidenciaRepository historicRepo;
    private final InformeReservesService informeReservesService;
    private final ClientRepository clientRepository;

    public InformeController(HistoricIncidenciaRepository historicRepo, InformeReservesService informeReservesService, ClientRepository clientRepository) {
        this.historicRepo = historicRepo;
        this.informeReservesService = informeReservesService;
        this.clientRepository = clientRepository;
    }

    @GetMapping("/incidencies")
    public String informeIncidencies(@RequestParam(required = false) String matricula, Model model) {

        boolean cercat = (matricula != null && !matricula.isBlank());

        List<HistoricIncidencia> incidencies;
        if (!cercat) {
            incidencies = historicRepo.findAllByOrderByDataHoraDesc();
        } else {
            incidencies = historicRepo.findByMatriculaIgnoreCaseOrderByDataHoraDesc(matricula.trim().toUpperCase());
        }

        double costTotal = incidencies.stream()
                .mapToDouble(i -> i.getCost() == null ? 0.0 : i.getCost())
                .sum();

        model.addAttribute("incidencies", incidencies);
        model.addAttribute("matricula", matricula);
        model.addAttribute("totalIncidencies", incidencies.size());
        model.addAttribute("costTotal", costTotal);
        model.addAttribute("cercat", cercat);

        return "informes/incidencies-per-vehicle";
    }

    @GetMapping("/reserves-per-client")
    public String informeReservesPerClient(
            @RequestParam(value = "clientDni", required = false) String clientDni,
            Model model
    ) {
        String dni = (clientDni == null) ? "" : clientDni.trim();

        var resultat = informeReservesService.obtenirInforme(dni.isBlank() ? null : dni);

        model.addAttribute("clients", clientRepository.findAllByOrderByNomAsc());
        model.addAttribute("clientSeleccionat", dni);

        model.addAttribute("files", resultat.files());
        model.addAttribute("totalReserves", resultat.totalReserves());
        model.addAttribute("totalImport", resultat.totalImport());

       
        model.addAttribute("cercat", !dni.isBlank());

        return "informes/reserves-per-client";
    }

}
