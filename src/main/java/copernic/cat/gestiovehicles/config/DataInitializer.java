package copernic.cat.gestiovehicles.config;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.model.Admin;
import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(UsuariRepository usuariRepository,
                                PasswordEncoder passwordEncoder) {
        return args -> {

            // ===== ADMIN =====
            String adminEmail = "admin@test.com";
            if (!usuariRepository.existsByEmail(adminEmail)) {

                Admin admin = new Admin();
                admin.setNom("Administrador");
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode("1234")); 
                admin.setRol(Usuaris.Rol.ADMIN);
                admin.setSuperAdmin(true);

                usuariRepository.save(admin);
            }

            // ===== AGENT =====
            String agentEmail = "agent@test.com";
            if (!usuariRepository.existsByEmail(agentEmail)) {

                Agent agent = new Agent();
                agent.setNom("Agent de prova");
                agent.setEmail(agentEmail);
                agent.setPassword(passwordEncoder.encode("1234"));
                agent.setRol(Usuaris.Rol.AGENT);

                usuariRepository.save(agent);
            }

        };
    }
}

