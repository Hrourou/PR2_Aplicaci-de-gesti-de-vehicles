package copernic.cat.gestiovehicles.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 *
 * @author bharr
 */

@Controller
@RequestMapping("/vehicles") // Totes les rutes comencen per /vehicles
public class LoginController {

    /**
     * Mostra el formulari de login.
     * Si Spring Security redirigeix amb ?error, es mostra el missatge.
     * @param error
     * @param model
     * @return 
     */
    @GetMapping("/login")
    public String loginForm(
            @RequestParam(value = "error", required = false) String error,
            Model model) {

        if (error != null) {
            model.addAttribute("error", "Credencials incorrectes");
        }

        return "login"; // template login.html
    }
}

