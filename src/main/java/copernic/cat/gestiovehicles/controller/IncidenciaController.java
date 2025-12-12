/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.EstatIncidencia;
import copernic.cat.gestiovehicles.model.Incidencia;
import copernic.cat.gestiovehicles.service.IncidenciaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class IncidenciaController {

    @Autowired
    private IncidenciaService incidenciaService;

    // Mostrar el formulario de alta
    @GetMapping("/incidencias/alta")
    public String mostrarFormAlta(Model model) {
        model.addAttribute("incidencia", new Incidencia());       // Objeto vacío para el formulario
        model.addAttribute("estats", EstatIncidencia.values());    // Enum de estados
        model.addAttribute("vehicles", incidenciaService.getAllVehicles()); // Lista de vehículos
        model.addAttribute("tipusIncidencies", incidenciaService.getTipusIncidencies()); // Tipos de incidencia
        return "alta-incidencia";  // Nombre del HTML en templates/
    }

    // Procesar el formulario al enviar
    @PostMapping("/incidencias/alta")
    public String altaIncidencia(Incidencia incidencia) {
        incidenciaService.altaIncidencia(incidencia);  // Guardar incidencia
        return "redirect:/incidencias/alta";           // Redirigir al mismo formulario
    }
}
