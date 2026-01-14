package copernic.cat.gestiovehicles.config;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.model.Admin;
import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.Client;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsuaris(
            UsuariRepository usuariRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {

            // =====================
            // ADMIN
            // =====================
            if (usuariRepository.findByEmail("admin@test.com") == null) {
                Admin admin = new Admin();
                admin.setNom("Administrador");
                admin.setEmail("admin@test.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRol(Usuaris.Rol.ADMIN);  // <<< IMPORTANTE
                admin.setSuperAdmin(true);        // opcional
                usuariRepository.save(admin);
            }

            // =====================
            // AGENT
            // =====================
            if (usuariRepository.findByEmail("agent@test.com") == null) {
                Agent agent = new Agent();
                agent.setNom("Agent Principal");
                agent.setEmail("agent@test.com");
                agent.setPassword(passwordEncoder.encode("agent123"));
                agent.setRol(Usuaris.Rol.AGENT);  // <<< IMPORTANTE

                // Campos obligatorios según la estructura de BD que indicaste
                agent.setOficina("Oficina Central");
                agent.setActiu(true);
                agent.setDni("12345678A");
                agent.setTelefon("600000001");

                usuariRepository.save(agent);
            }

            // =====================
            // CLIENT
            // =====================
            if (usuariRepository.findByEmail("client@test.com") == null) {
                Client client = new Client();
                client.setNom("Client Prova");
                client.setEmail("client@test.com");
                client.setPassword(passwordEncoder.encode("client123"));
                client.setRol(Usuaris.Rol.CLIENT); // <<< IMPORTANTE

                // Client.telefon es NOT NULL en la entidad -> asignar
                client.setTelefon("600000002");

                usuariRepository.save(client);
            }

        };
    }
}

