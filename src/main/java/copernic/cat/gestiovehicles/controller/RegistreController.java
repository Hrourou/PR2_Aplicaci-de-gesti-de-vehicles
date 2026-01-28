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
import java.time.LocalDate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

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
        model.addAttribute("avui", java.time.LocalDate.now());
        return "registre";
    }

    @PostMapping("/registre")
    public String registrar(
            @Valid @ModelAttribute("registre") RegistreClientDto dto,
            BindingResult result,
            Model model
    ) {
        // Normalizar
        if (dto.getEmail() != null) {
            dto.setEmail(dto.getEmail().trim().toLowerCase());
        }
        if (dto.getNumeroIdentificacio() != null) {
            dto.setNumeroIdentificacio(dto.getNumeroIdentificacio().trim().toUpperCase());
        }

        // 1) Validaciones DTO
        if (result.hasErrors()) {
            return "registre";
        }

        // 2) Validación fechas: hoy <= fecha <= 31/12/2060
        LocalDate avui = LocalDate.now();
        LocalDate limit = LocalDate.of(2060, 12, 31);

        // Document
        if (dto.getCaducitatDocument() != null) {
            if (dto.getCaducitatDocument().isBefore(avui)) {
                result.rejectValue(
                        "caducitatDocument",
                        "caducitatDocument.min",
                        "La data de caducitat del document no pot ser anterior a avui"
                );
            } else if (dto.getCaducitatDocument().isAfter(limit)) {
                result.rejectValue(
                        "caducitatDocument",
                        "caducitatDocument.max",
                        "La data de caducitat del document no pot ser posterior al 31/12/2060"
                );
            }
        }

        // Llicència
        if (dto.getCaducitatLlicencia() != null) {
            if (dto.getCaducitatLlicencia().isBefore(avui)) {
                result.rejectValue(
                        "caducitatLlicencia",
                        "caducitatLlicencia.min",
                        "La data de caducitat de la llicència no pot ser anterior a avui"
                );
            } else if (dto.getCaducitatLlicencia().isAfter(limit)) {
                result.rejectValue(
                        "caducitatLlicencia",
                        "caducitatLlicencia.max",
                        "La data de caducitat de la llicència no pot ser posterior al 31/12/2060"
                );
            }
        }

        // 3) Imágenes obligatorias (por campo)
        if (dto.getDocumentImage() == null || dto.getDocumentImage().isEmpty()) {
            result.rejectValue("documentImage", "documentImage.buit", "La imatge del document és obligatòria");
        }
        if (dto.getLicenseImage() == null || dto.getLicenseImage().isEmpty()) {
            result.rejectValue("licenseImage", "licenseImage.buit", "La imatge de la llicència és obligatòria");
        }

        if (result.hasErrors()) {
            return "registre";
        }

        // 4) Duplicados
        String email = dto.getEmail();
        String dni = dto.getNumeroIdentificacio();

        if (usuariRepository.existsByEmail(email)) {
            result.rejectValue("email", "email.duplicat", "Aquest email ja està registrat");
            return "registre";
        }
        if (usuariRepository.existsById(dni)) {
            result.rejectValue("numeroIdentificacio", "dni.duplicat", "Aquest DNI ja està registrat");
            return "registre";
        }

        String dniId = null;
        String licId = null;

        try {
            // Guardar imágenes
            dniId = clientImageService.save(dto.getDocumentImage());
            licId = clientImageService.save(dto.getLicenseImage());

            // Crear entidad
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

            clientRepository.saveAndFlush(client);

            return "registre-pendent";

        } catch (jakarta.validation.ConstraintViolationException ex) {

            ex.getConstraintViolations().forEach(v -> {
                String camp = v.getPropertyPath().toString();

                if (camp.equals("dni") || camp.equals("numeroIdentificacio")) {
                    result.rejectValue("numeroIdentificacio", "dni.invalid", v.getMessage());
                } else if (camp.equals("email")) {
                    result.rejectValue("email", "email.invalid", v.getMessage());
                } else {
                    result.reject("registre.invalid", v.getMessage()); // global
                }
            });

            rollbackImatges(dniId, licId);
            return "registre";

        } catch (Exception e) {
            rollbackImatges(dniId, licId);
            e.printStackTrace();
            model.addAttribute("errorRegistre", "Error guardant el registre");
            return "registre";
        }
    }

    private void rollbackImatges(String dniId, String licId) {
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
    }
}
