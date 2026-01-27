/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.dto.ClientEditDto;
import copernic.cat.gestiovehicles.dto.RegistreClientDto;
import copernic.cat.gestiovehicles.model.Client;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.model.Usuaris.Rol;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import copernic.cat.gestiovehicles.repository.ClientRepository;
import copernic.cat.gestiovehicles.service.ClientImageService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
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

    @GetMapping("/{dni}/editar")
    public String formEditar(@PathVariable String dni, Model model) {

        String dniUpper = dni.toUpperCase();

        Usuaris u = usuariRepository.findById(dniUpper)
                .orElseThrow(() -> new IllegalArgumentException("Usuari no trobat"));

        if (!(u instanceof Client client)) {
            throw new IllegalArgumentException("Només es poden editar clients");
        }

        // ✅ Rellenar DTO con datos actuales del cliente
        ClientEditDto dto = new ClientEditDto();
        dto.setNom(client.getNom());
        dto.setCognoms(client.getCognoms());
        dto.setNacionalitat(client.getNacionalitat());
        dto.setTelefon(client.getTelefon());
        dto.setAdrecaDomicili(client.getAdrecaDomicili());
        dto.setTipusLlicencia(client.getTipusLlicencia());
        dto.setCaducitatDocument(client.getCaducitatDocument());
        dto.setCaducitatLlicencia(client.getCaducitatLlicencia());
        dto.setNumeroTargeta(client.getNumeroTargeta());
        dto.setPassword(""); // vacío (opcional)

        model.addAttribute("clientEdit", dto);

        // Solo lectura en el HTML
        model.addAttribute("dni", dniUpper);
        model.addAttribute("email", client.getEmail());

        model.addAttribute("backUrl", "/admin/validacions/usuaris");
        return "admin-client-edit";
    }

    @PostMapping("/{dni}/actualitzar")
    public String guardarEdicio(
            @PathVariable String dni,
            @Valid @ModelAttribute("clientEdit") ClientEditDto form,
            BindingResult result,
            @RequestParam(value = "documentImage", required = false) MultipartFile documentImage,
            @RequestParam(value = "licenseImage", required = false) MultipartFile licenseImage,
            Model model
    ) {
        String dniUpper = dni.toUpperCase();

        Usuaris u = usuariRepository.findById(dniUpper)
                .orElseThrow(() -> new IllegalArgumentException("Usuari no trobat"));

        if (!(u instanceof Client client)) {
            throw new IllegalArgumentException("Només es poden editar clients");
        }

        // ✅ Si hay errores, volver al form SIN perder datos
        if (result.hasErrors()) {
            model.addAttribute("dni", dniUpper);
            model.addAttribute("email", client.getEmail());
            model.addAttribute("backUrl", "/admin/validacions/usuaris");
            return "admin-client-edit";
        }

        // ✅ Actualizar campos permitidos
        client.setNom(form.getNom().trim());
        client.setCognoms(form.getCognoms().trim());
        client.setNacionalitat(form.getNacionalitat().trim());
        client.setTelefon(form.getTelefon());
        client.setAdrecaDomicili(form.getAdrecaDomicili());
        client.setTipusLlicencia(form.getTipusLlicencia());
        client.setNumeroTargeta(form.getNumeroTargeta());

        // ✅ Fechas: aquí ya vienen bien por el DTO + DateTimeFormat
        client.setCaducitatDocument(form.getCaducitatDocument());
        client.setCaducitatLlicencia(form.getCaducitatLlicencia());

        // ✅ Password opcional
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            if (form.getPassword().length() < 6) {
                result.rejectValue("password", "password.short", "La contrasenya ha de tenir mínim 6 caràcters");

                model.addAttribute("dni", dniUpper);
                model.addAttribute("email", client.getEmail());
                model.addAttribute("backUrl", "/admin/validacions/usuaris");
                return "admin-client-edit";
            }
            client.setPassword(passwordEncoder.encode(form.getPassword()));
        }

        // ✅ Imágenes opcionales
        try {
            if (documentImage != null && !documentImage.isEmpty()) {
                clientImageService.deleteById(client.getDniImageId());
                client.setDniImageId(clientImageService.save(documentImage));
            }
            if (licenseImage != null && !licenseImage.isEmpty()) {
                clientImageService.deleteById(client.getLlicenciaImageId());
                client.setLlicenciaImageId(clientImageService.save(licenseImage));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        clientRepository.save(client);

        return "redirect:/admin/validacions/usuaris";
    }

    @GetMapping("/usuaris/cercar")
    public String cercarClientPerEmail(@RequestParam String email, Model model) {

        String emailClean = email.trim().toLowerCase();

        return clientRepository.findByEmailIgnoreCase(emailClean)
                .map(client -> {
                    model.addAttribute("usuaris", java.util.List.of(client));
                    return "admin-usuaris-llista";
                })
                .orElseGet(() -> {
                    model.addAttribute("usuaris", usuariRepository.findByRolAndEnabledTrue(Usuaris.Rol.CLIENT));
                    model.addAttribute("error", "No s'ha trobat cap client amb aquest email");
                    return "admin-usuaris-llista";
                });
    }

    @GetMapping("/filtrar")
    public String filtrarClients(
            @RequestParam(required = false) String nacionalitat,
            @RequestParam(required = false) String cognom,
            @RequestParam(required = false) String telefon,
            Model model
    ) {
        List<Client> resultat = clientRepository.filtrar(
                nacionalitat == null ? "" : nacionalitat.trim(),
                cognom == null ? "" : cognom.trim(),
                telefon == null ? "" : telefon.trim()
        );

        model.addAttribute("usuaris", resultat);

        // Para mantener lo escrito en el formulario
        model.addAttribute("nacionalitat", nacionalitat);
        model.addAttribute("cognom", cognom);
        model.addAttribute("telefon", telefon);

        return "admin-usuaris-llista";
    }

    @PostMapping("/{dni}/eliminar")
    public String eliminarClient(
            @PathVariable String dni,
            Model model
    ) {
        String dniUpper = dni.toUpperCase();

        Usuaris u = usuariRepository.findById(dniUpper)
                .orElseThrow(() -> new IllegalArgumentException("Usuari no trobat"));

        if (!(u instanceof Client client)) {
            throw new IllegalArgumentException("Només es poden eliminar clients");
        }

        try {
            // 🗑️ Eliminar imágenes de Mongo/GridFS
            if (client.getDniImageId() != null) {
                clientImageService.deleteById(client.getDniImageId());
            }
            if (client.getLlicenciaImageId() != null) {
                clientImageService.deleteById(client.getLlicenciaImageId());
            }

            // 🗑️ Eliminar cliente (MySQL)
            clientRepository.delete(client);

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error eliminant el client");
            return "redirect:/admin/validacions/usuaris";
        }

        return "redirect:/admin/validacions/usuaris";
    }

}
