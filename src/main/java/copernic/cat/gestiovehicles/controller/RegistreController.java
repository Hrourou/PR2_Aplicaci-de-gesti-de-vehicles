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
            client.setCognoms(dto.getCognoms().trim());
            client.setNacionalitat(dto.getNacionalitat().trim());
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

            client.setEstatValidacio(Usuaris.EstatValidacio.PENDENT);
            client.setEnabled(false);

            clientRepository.save(client);
            return "registre-pendent";

        } catch (Exception e) {
            // rollback manual de Mongo si MySQL falla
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
            model.addAttribute("errorRegistre", "Error guardant el registre");
            return "registre";
        }
    }
}
