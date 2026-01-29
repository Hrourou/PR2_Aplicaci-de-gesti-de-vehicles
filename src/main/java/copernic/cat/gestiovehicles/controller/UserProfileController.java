package copernic.cat.gestiovehicles.controller;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.dto.ClientEditDto;
import copernic.cat.gestiovehicles.dto.PasswordChangeDto;
import copernic.cat.gestiovehicles.model.Client;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/perfil")
public class UserProfileController {

    @Autowired
    private UserService userService;

    @GetMapping
    public String veurePerfil(Model model, Authentication auth) {
        String email = auth.getName();
        Usuaris usuari = userService.buscarPerEmail(email);

        // Preparar DTO de edición
        if (!model.containsAttribute("clientDto")) {
            ClientEditDto dto = new ClientEditDto();
            dto.setNom(usuari.getNom());
            
            // Si es Cliente, rellenamos el resto
            if (usuari instanceof Client) {
                Client c = (Client) usuari;
                dto.setCognoms(c.getCognoms());
                dto.setNacionalitat(c.getNacionalitat());
                dto.setTelefon(c.getTelefon());
                dto.setAdrecaDomicili(c.getAdrecaDomicili());
                dto.setNumeroTargeta(c.getNumeroTargeta());
                dto.setTipusLlicencia(c.getTipusLlicencia());
                dto.setCaducitatDocument(c.getCaducitatDocument());
                dto.setCaducitatLlicencia(c.getCaducitatLlicencia());
            }
            model.addAttribute("clientDto", dto);
        }

        // Preparar DTO de Password
        if (!model.containsAttribute("passwordDto")) {
            model.addAttribute("passwordDto", new PasswordChangeDto());
        }

        model.addAttribute("usuari", usuari);
        model.addAttribute("esClient", usuari instanceof Client);
        
        return "perfil-usuari"; // Nombre de la template nueva
    }

    @PostMapping("/update")
    public String actualitzarDades(@Valid @ModelAttribute("clientDto") ClientEditDto clientDto,
                                   BindingResult result,
                                   Authentication auth,
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        
        if (result.hasErrors()) {
            // Recargamos datos necesarios para la vista si hay error
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.clientDto", result);
            redirectAttributes.addFlashAttribute("clientDto", clientDto);
            return "redirect:/perfil";
        }

        try {
            userService.actualitzarPerfilClient(auth.getName(), clientDto);
            redirectAttributes.addFlashAttribute("ok", "Dades actualitzades correctament!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualitzar: " + e.getMessage());
        }

        return "redirect:/perfil";
    }

    @PostMapping("/password")
    public String canviarPassword(@Valid @ModelAttribute("passwordDto") PasswordChangeDto passwordDto,
                                  BindingResult result,
                                  Authentication auth,
                                  RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.passwordDto", result);
            redirectAttributes.addFlashAttribute("passwordDto", passwordDto);
            return "redirect:/perfil";
        }

        try {
            userService.canviarPassword(auth.getName(), passwordDto);
            redirectAttributes.addFlashAttribute("ok", "Contrasenya modificada correctament!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/perfil";
    }
}