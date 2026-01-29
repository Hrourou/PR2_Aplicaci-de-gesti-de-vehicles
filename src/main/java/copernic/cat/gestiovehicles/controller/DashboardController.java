package copernic.cat.gestiovehicles.controller;

/**
 *
 * @author bharr
 */
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    // ================== ADMIN ==================
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminDashboard(@AuthenticationPrincipal User user, Model model) {
        model.addAttribute("username", user.getUsername());
        model.addAttribute("role", "ADMIN");
        return "admin"; // tu plantilla admin/dashboard.html
    }

    // ================== AGENT ==================
    @GetMapping("/agent")
    @PreAuthorize("hasRole('AGENT')")
    public String agentDashboard(@AuthenticationPrincipal User user, Model model) {
        model.addAttribute("username", user.getUsername());
        model.addAttribute("role", "AGENT");
        return "agent"; // tu plantilla agent/dashboard.html
    }

    // ================== CLIENT ==================
    @GetMapping("/client")
    @PreAuthorize("hasRole('CLIENT')")
    public String clientDashboard(@AuthenticationPrincipal User user, Model model) {
        model.addAttribute("username", user.getUsername());
        model.addAttribute("role", "CLIENT");
        return "client"; // tu plantilla client/dashboard.html
    }

}


