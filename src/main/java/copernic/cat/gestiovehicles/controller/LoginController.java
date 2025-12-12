package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 *
 * @author bharr
 */

@Controller
@RequestMapping("/vehicles") //Totes rutes han de tenir un /vehicles primer.
public class LoginController {

    @Autowired
    private AuthService authService;


    @GetMapping("/login")
    public String loginForm() {
        return "login"; //template login html
    }

    /*
    Rep l'email i password i els envia a authService
    */
    @PostMapping("/login")
public String login(
        @RequestParam String email,
        @RequestParam String password,
        HttpSession session,
        Model model) {

    System.out.println("🟦 [LOGIN] Email recibido: " + email);
    System.out.println("🟦 [LOGIN] Password recibida: " + password);

    Usuaris user = authService.login(email, password); //Comprova si l'usuari es real o no

    System.out.println("🟩 [LOGIN] Usuario retornado por AuthService: " + user);

    if (user == null) {
        model.addAttribute("error", "Credencials incorrectes");
        return "login";
    }

    session.setAttribute("usuari", user); //Guarda l'usuari 
    return "redirect:/vehicles/nou";
}

}

