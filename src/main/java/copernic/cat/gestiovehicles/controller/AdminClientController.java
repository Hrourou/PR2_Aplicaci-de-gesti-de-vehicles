/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.dto.RegistreClientDto;
import copernic.cat.gestiovehicles.model.Client;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.model.Usuaris.Rol;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import copernic.cat.gestiovehicles.repository.ClientRepository;
import copernic.cat.gestiovehicles.service.ClientImageService;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author orjon
 */
@Controller
@RequestMapping("/admin/clients")
public class AdminClientController {

    private final UsuariRepository usuariRepository;
    private final ClientRepository clientRepository;
    private final ClientImageService clientImageService;
    private final PasswordEncoder passwordEncoder;

    public AdminClientController(
            UsuariRepository usuariRepository,
            ClientRepository clientRepository,
            ClientImageService clientImageService,
            PasswordEncoder passwordEncoder
    ) {
        this.usuariRepository = usuariRepository;
        this.clientRepository = clientRepository;
        this.clientImageService = clientImageService;
        this.passwordEncoder = passwordEncoder;
    }

    // FORM (reutiliza registre.html)
    @GetMapping("/nou")
    public String formNouClient(Model model) {
        model.addAttribute("registre", new RegistreClientDto());
        model.addAttribute("adminCreate", true); // bandera para el html
        return "registre";
    }

    // CREAR DIRECTO (sin validación admin)
    @PostMapping("/nou")
    public String crearNouClient(
            @Valid @ModelAttribute("registre") RegistreClientDto dto,
            BindingResult result,
            @RequestParam("documentImage") MultipartFile documentImage,
            @RequestParam("licenseImage") MultipartFile licenseImage,
            Model model
    ) {
        model.addAttribute("adminCreate", true);

        if (result.hasErrors()) {
            return "registre";
        }

        if (documentImage == null || documentImage.isEmpty()) {
            model.addAttribute("errorRegistre", "La imatge del document és obligatòria");
            return "registre";
        }
        if (licenseImage == null || licenseImage.isEmpty()) {
            model.addAttribute("errorRegistre", "La imatge de la llicència és obligatòria");
            return "registre";
        }

        String email = dto.getEmail().trim().toLowerCase();
        if (usuariRepository.existsByEmail(email)) {
            model.addAttribute("errorRegistre", "Aquest email ja està registrat");
            return "registre";
        }

        String dni = dto.getNumeroIdentificacio().trim().toUpperCase();
        if (usuariRepository.existsById(dni)) {
            model.addAttribute("errorRegistre", "Aquest DNI ja està registrat");
            return "registre";
        }

        String dniId = null;
        String licId = null;

        try {
            dniId = clientImageService.save(documentImage);
            licId = clientImageService.save(licenseImage);

            Client client = new Client();
            client.setNom(dto.getNom().trim());
            client.setEmail(email);
            client.setPassword(passwordEncoder.encode(dto.getPassword()));
            client.setRol(Rol.CLIENT);

            client.setTelefon(dto.getTelefon().trim());
            client.setDni(dni);
            client.setNumeroIdentificacio(dni);

            client.setCaducitatDocument(dto.getCaducitatDocument());
            client.setTipusLlicencia(dto.getTipusLlicencia().trim());
            client.setCaducitatLlicencia(dto.getCaducitatLlicencia());
            client.setNumeroTargeta(dto.getNumeroTargeta().trim());
            client.setAdrecaDomicili(dto.getAdrecaDomicili().trim());

            client.setDniImageId(dniId);
            client.setLlicenciaImageId(licId);

            // DIRECTO VALIDADO (admin crea directamente)
            client.setEstatValidacio(Usuaris.EstatValidacio.ACCEPTAT);
            client.setEnabled(true);

            clientRepository.save(client);

            return "redirect:/admin/validacions/usuaris";

        } catch (Exception e) {
            // rollback Mongo si MySQL falla
            try {
                if (dniId != null) {
                    clientImageService.deleteById(dniId);
                }
            } catch (Exception ignored) {
            }
            try {
                if (licId != null) {
                    clientImageService.deleteById(licId);
                }
            } catch (Exception ignored) {
            }

            e.printStackTrace();
            model.addAttribute("errorRegistre", "Error guardant el client");
            return "registre";
        }
    }

    @GetMapping("/{dni}")
    public String veureDetall(@PathVariable String dni, Model model) {
        Usuaris usuari = usuariRepository.findById(dni.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Usuari no trobat"));

        model.addAttribute("usuari", usuari);
        model.addAttribute("backUrl", "/admin/validacions/usuaris");
        return "admin-usuari-detall";
    }

    @PostMapping("/{dni}/eliminar")
    public String eliminarClient(@PathVariable String dni) {
        Usuaris u = usuariRepository.findById(dni.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Usuari no trobat"));

        if (u.getRol() != Usuaris.Rol.CLIENT) {
            throw new IllegalArgumentException("Només es poden eliminar clients");
        }

        if (u instanceof Client client) {
            clientImageService.deleteById(client.getDniImageId());
            clientImageService.deleteById(client.getLlicenciaImageId());
        }

        usuariRepository.delete(u);
        return "redirect:/admin/validacions/usuaris";
    }
}
