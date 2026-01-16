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
        if (result.hasErrors()) {
            model.addAttribute("adminCreate", true);
            return "registre";
        }

        if (documentImage == null || documentImage.isEmpty()) {
            model.addAttribute("adminCreate", true);
            model.addAttribute("errorRegistre", "La imatge del document és obligatòria");
            return "registre";
        }
        if (licenseImage == null || licenseImage.isEmpty()) {
            model.addAttribute("adminCreate", true);
            model.addAttribute("errorRegistre", "La imatge de la llicència és obligatòria");
            return "registre";
        }

        String email = dto.getEmail().trim().toLowerCase();
        if (usuariRepository.existsByEmail(email)) {
            model.addAttribute("adminCreate", true);
            model.addAttribute("errorRegistre", "Aquest email ja està registrat");
            return "registre";
        }

        try {
            String dniId = clientImageService.save(documentImage);
            String licId = clientImageService.save(licenseImage);

            Client client = new Client();
            client.setNom(dto.getNom().trim());
            client.setEmail(email);
            client.setPassword(passwordEncoder.encode(dto.getPassword()));
            client.setRol(Rol.CLIENT);

            client.setTelefon(dto.getTelefon().trim());
            client.setNumeroIdentificacio(dto.getNumeroIdentificacio().trim().toUpperCase());
            client.setCaducitatDocument(dto.getCaducitatDocument());
            client.setTipusLlicencia(dto.getTipusLlicencia().trim());
            client.setCaducitatLlicencia(dto.getCaducitatLlicencia());
            client.setNumeroTargeta(dto.getNumeroTargeta().trim());
            client.setAdrecaDomicili(dto.getAdrecaDomicili().trim());

            client.setDniImageId(dniId);
            client.setLlicenciaImageId(licId);

            //DIRECTO VALIDADO
            client.setEstatValidacio(Usuaris.EstatValidacio.ACCEPTAT);
            client.setEnabled(true);

            clientRepository.save(client);

            // volver a la lista de clientes
            return "redirect:/admin/validacions/usuaris";

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("adminCreate", true);
            model.addAttribute("errorRegistre", "Error guardant el client");
            return "registre";
        }

    }

    @GetMapping("/{id}")
    public String veureDetall(@PathVariable Long id, Model model) {
        Usuaris usuari = usuariRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuari no trobat"));

        model.addAttribute("usuari", usuari);
        model.addAttribute("backUrl", "/admin/validacions/usuaris"); // lista clientes
        return "admin-usuari-detall";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminarClient(@PathVariable Long id) {

        // 1) Buscar usuario
        Usuaris u = usuariRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuari no trobat"));

        // 2) Solo permitir borrar CLIENT (opcional pero recomendable)
        if (u.getRol() != Usuaris.Rol.CLIENT) {
            throw new IllegalArgumentException("Només es poden eliminar clients");
        }

        // 3) Si es Client, borrar imágenes Mongo
        if (u instanceof Client client) {
            clientImageService.deleteById(client.getDniImageId());
            clientImageService.deleteById(client.getLlicenciaImageId());
        }

        // 4) Borrar de MySQL (JOINED: borra usuaris + clients)
        usuariRepository.delete(u);

        return "redirect:/admin/validacions/usuaris";
    }
}
