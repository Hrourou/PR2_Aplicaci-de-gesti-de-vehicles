/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author orjon
 */
@Controller
@RequestMapping("/admin/validacions")
public class AdminValidacioController {

    private final UsuariRepository usuariRepository;

    public AdminValidacioController(UsuariRepository usuariRepository) {
        this.usuariRepository = usuariRepository;
    }

    @GetMapping("/pendents")
    public String llistarPendents(Model model) {
        model.addAttribute(
                "usuaris",
                usuariRepository.findByEnabledFalse()
        );
        return "admin-usuaris-pendents";
    }

    @PostMapping("/{id}/acceptar")
    public String acceptar(@PathVariable Long id) {
        Usuaris u = usuariRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuari no trobat"));

        u.setEstatValidacio(Usuaris.EstatValidacio.ACCEPTAT);
        u.setEnabled(true);

        usuariRepository.saveAndFlush(u);

        return "redirect:/admin/validacions/pendents";
    }

    @PostMapping("/{id}/rebutjar")
    public String rebutjar(@PathVariable Long id) {

        // (opcional) comprobar que existe
        Usuaris u = usuariRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuari no trobat"));

        // borrar de la BD
        usuariRepository.delete(u);

        return "redirect:/admin/validacions/pendents";
    }

    @GetMapping("/{id}/detall")
    public String veureDetall(@PathVariable Long id, Model model) {
        Usuaris usuari = usuariRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuari no trobat"));
        model.addAttribute("usuari", usuari);
        model.addAttribute("backUrl", "/admin/validacions/pendents");
        return "admin-usuari-detall";
    }
    

    @GetMapping("/usuaris")
    public String llistarUsuaris(Model model) {
        model.addAttribute("usuaris", usuariRepository.findByRolAndEnabledTrue(Usuaris.Rol.CLIENT));
        return "admin-usuaris-llista";
    }
}
