/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.dto.RegistreClientDto;
import copernic.cat.gestiovehicles.model.Client;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.model.Usuaris.Rol;
import copernic.cat.gestiovehicles.repository.ClientRepository;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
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
public class RegistreController {

    private final ClientRepository clientRepository;
    private final UsuariRepository usuariRepository;
    private final ClientImageService clientImageService;
    private final PasswordEncoder passwordEncoder;

    public RegistreController(
            ClientRepository clientRepository,
            UsuariRepository usuariRepository,
            ClientImageService clientImageService,
            PasswordEncoder passwordEncoder
    ) {
        this.clientRepository = clientRepository;
        this.usuariRepository = usuariRepository;
        this.clientImageService = clientImageService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/registre")
    public String form(Model model) {
        model.addAttribute("registre", new RegistreClientDto());
        return "registre";
    }

    @PostMapping("/registre")
    public String registrar(
            @Valid @ModelAttribute("registre") RegistreClientDto dto,
            BindingResult result,
            @RequestParam("documentImage") MultipartFile documentImage,
            @RequestParam("licenseImage") MultipartFile licenseImage,
            Model model
    ) {
        // 1) Validaciones DTO
        if (result.hasErrors()) {
            return "registre";
        }

        // 2) Validar que se hayan subido imágenes
        if (documentImage == null || documentImage.isEmpty()) {
            model.addAttribute("errorRegistre", "La imatge del document és obligatòria");
            return "registre";
        }
        if (licenseImage == null || licenseImage.isEmpty()) {
            model.addAttribute("errorRegistre", "La imatge de la llicència és obligatòria");
            return "registre";
        }

        // 3) Email duplicado
        String email = dto.getEmail().trim().toLowerCase();
        if (usuariRepository.existsByEmail(email)) {
            model.addAttribute("errorRegistre", "Aquest email ja està registrat");
            return "registre";
        }

        try {
            // 4) Guardar imágenes en Mongo usando SERVICE
            String dniId = clientImageService.save(documentImage);
            String licId = clientImageService.save(licenseImage);

            // 5) Crear Client (MySQL) con IDs Mongo
            Client client = new Client();
            client.setNom(dto.getNom().trim());
            client.setEmail(email);
            client.setPassword(passwordEncoder.encode(dto.getPassword()));
            client.setRol(Rol.CLIENT);

            client.setTelefon(dto.getTelefon().trim());
            client.setNumeroIdentificacio(
                    dto.getNumeroIdentificacio().trim().toUpperCase()
            );
            client.setCaducitatDocument(dto.getCaducitatDocument());
            client.setTipusLlicencia(dto.getTipusLlicencia().trim().toUpperCase());
            client.setCaducitatLlicencia(dto.getCaducitatLlicencia());
            client.setNumeroTargeta(dto.getNumeroTargeta().trim());
            client.setAdrecaDomicili(dto.getAdrecaDomicili().trim());

            // Guardar IDs Mongo tal cual (String)
            client.setDniImageId(dniId);
            client.setLlicenciaImageId(licId);
            client.setEstatValidacio(Usuaris.EstatValidacio.PENDENT);
            client.setEnabled(false);

            clientRepository.save(client);

            return "registre-pendent";

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("errorRegistre", "Error guardant el registre");
            return "registre";
        }
    }
}
