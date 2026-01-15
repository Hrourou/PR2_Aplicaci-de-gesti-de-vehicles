package copernic.cat.gestiovehicles.config;

/**
 *
 * @author bharr
 */
import copernic.cat.gestiovehicles.model.Admin;
import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.model.Client;
import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import copernic.cat.gestiovehicles.repository.AgentRepository;


@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsuaris(
            UsuariRepository usuariRepository,
            AgentRepository agentRepository,
            PasswordEncoder passwordEncoder,
            LocalitzacioRepository localitzacioRepository
    ) {
        return args -> {

            // ADMIN
            if (usuariRepository.findByEmail("admin@test.com") == null) {
                Admin admin = new Admin();
                admin.setNom("Administrador");
                admin.setEmail("admin@test.com");
                admin.setPassword(passwordEncoder.encode("1234"));
                admin.setRol(Usuaris.Rol.ADMIN);
                admin.setSuperAdmin(true);
                usuariRepository.save(admin);
            }

            // AGENT
            if (usuariRepository.findByEmail("agent@test.com") == null) {
                Localitzacio loc = localitzacioRepository.findById(2L)
                        .orElseThrow(() -> new RuntimeException("Localització no trobada"));
                Agent agent = new Agent();
                agent.setNom("Agent Principal");
                agent.setEmail("agent@test.com");
                agent.setPassword(passwordEncoder.encode("agent123"));
                agent.setRol(Usuaris.Rol.AGENT);
                agent.setDni("12345678A");
                agent.setCognom("12345678A");
                agent.setAdreca("Carrer xx de xx");
                agent.setLocalitzacio(loc);
                agentRepository.save(agent);
            }

            // CLIENT
            if (usuariRepository.findByEmail("client@test.com") == null) {
                Client client = new Client();
                client.setNom("Client Prova");
                client.setEmail("client@test.com");
                client.setPassword(passwordEncoder.encode("1234"));
                client.setRol(Usuaris.Rol.CLIENT);
                client.setTelefon("600000002");
                usuariRepository.save(client);
            }

        };
    }
}
