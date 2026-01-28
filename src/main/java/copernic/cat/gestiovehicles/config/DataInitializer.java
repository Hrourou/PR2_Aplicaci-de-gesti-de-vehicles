package copernic.cat.gestiovehicles.config;

import copernic.cat.gestiovehicles.model.Admin;
import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.repository.AgentRepository;

import copernic.cat.gestiovehicles.model.Client;
import copernic.cat.gestiovehicles.model.TipusVehicle;
import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.model.VehicleFoto;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import copernic.cat.gestiovehicles.repository.VehicleFotoRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            UsuariRepository usuariRepository,
            AgentRepository agentRepository,
            PasswordEncoder passwordEncoder,
            LocalitzacioRepository localitzacioRepository,
            VehicleRepository vehicleRepository,
            VehicleFotoRepository vehicleFotoRepository,
            ResourceLoader resourceLoader
    ) {
        return args -> {

            // 1) ADMIN
            String adminEmail = "admin@test.com";
            if (!usuariRepository.existsByEmail(adminEmail)) {
                Admin admin = new Admin();
                admin.setDni("65315163Q");
                admin.setEnabled(true);
                admin.setEstatValidacio(Usuaris.EstatValidacio.ACCEPTAT);
                admin.setNom("Administrador");
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode("12345678"));
                admin.setRol(Usuaris.Rol.ADMIN);
                admin.setSuperAdmin(true);
                usuariRepository.save(admin);
            }

            // 2) AGENTS (pueden existir sin localització)
            Agent a1 = ensureAgent(
                    agentRepository, usuariRepository, passwordEncoder,
                    "32346520X", "agent@test.com",
                    "Agent Principal", "Cognom Agent", "Carrer xx de xx"
            );

            // necesitamos 3 agentes (uno por localización).
            Agent a2 = ensureAgent(
                    agentRepository, usuariRepository, passwordEncoder,
                    "30684662V", "agent2@test.com",
                    "Agent 2", "Cognom 2", "Carrer 2"
            );

            Agent a3 = ensureAgent(
                    agentRepository, usuariRepository, passwordEncoder,
                    "72430961M", "agent3@test.com",
                    "Agent 3", "Cognom 3", "Carrer 3"
            );

            // 3) CLIENT
            if (usuariRepository.findByEmail("client@test.com") == null) {
                Client client = new Client();

                String dniClient = "13724529S";

                client.setDni(dniClient);
                client.setNumeroIdentificacio(dniClient);

                client.setNom("Client");
                client.setCognoms("Prova");
                client.setNacionalitat("Espanyola");

                client.setEmail("client@test.com");
                client.setPassword(passwordEncoder.encode("12345678"));
                client.setRol(Usuaris.Rol.CLIENT);

                client.setEnabled(true);
                client.setEstatValidacio(Usuaris.EstatValidacio.ACCEPTAT);

                client.setTelefon("600000002");

                // CAMPOS OBLIGATORIOS
                client.setNumeroTargeta("4111111111111111");
                client.setTipusLlicencia("B");
                client.setCaducitatLlicencia(LocalDate.now().plusYears(5));
                client.setCaducitatDocument(LocalDate.now().plusYears(10));
                client.setAdrecaDomicili("Carrer de prova 123, Barcelona");

                usuariRepository.save(client);
            }

            // 4) LOCALITZACIONS (AHORA SIEMPRE con agente)
            Localitzacio l1 = ensureLocalitzacio(localitzacioRepository,
                    "08001", "Barcelona Centre", "Carrer Major 1", "Barcelona", 10, a1);

            Localitzacio l2 = ensureLocalitzacio(localitzacioRepository,
                    "08901", "L'Hospitalet", "Av. del Metro 12", "L'Hospitalet de Llobregat", 8, a2);

            Localitzacio l3 = ensureLocalitzacio(localitzacioRepository,
                    "08201", "Sabadell", "Plaça Nova 3", "Sabadell", 6, a3);

            // 5) VEHICLES + FOTO seed (desde resources/static/img)
            ensureVehicle(vehicleRepository, vehicleFotoRepository, resourceLoader, "1111AAA", l1,
                    "Audi A4", TipusVehicle.TURISME, 90, "Negre",
                    BigDecimal.valueOf(35.00), 300,
                    1, 10,
                    BigDecimal.valueOf(200.00),
                    "/img/audia4.jpg"
            );

            ensureVehicle(vehicleRepository, vehicleFotoRepository, resourceLoader, "2222BBB", l2,
                    "Volkswagen Golf", TipusVehicle.TURISME, 110, "Negre",
                    BigDecimal.valueOf(45.00), 350,
                    1, 14,
                    BigDecimal.valueOf(250.00),
                    "/img/golf.jpg"
            );

            ensureVehicle(vehicleRepository, vehicleFotoRepository, resourceLoader, "3333CCC", l2,
                    "Toyota Yaris", TipusVehicle.TURISME, 80, "Vermell",
                    BigDecimal.valueOf(30.00), 250,
                    2, 12,
                    BigDecimal.valueOf(180.00),
                    "/img/yaris.jpg"
            );

            ensureVehicle(vehicleRepository, vehicleFotoRepository, resourceLoader, "4444DDD", l3,
                    "Peugeot 3008", TipusVehicle.SUV, 130, "Gris",
                    BigDecimal.valueOf(55.00), 400,
                    1, 7,
                    BigDecimal.valueOf(350.00),
                    "/img/peugeot3008.jpg"
            );

        };
    }

    private Agent ensureAgent(
            AgentRepository agentRepository,
            UsuariRepository usuariRepository,
            PasswordEncoder passwordEncoder,
            String dni,
            String email,
            String nom,
            String cognom,
            String adreca
    ) {
        return agentRepository.findById(dni).orElseGet(() -> {

            if (usuariRepository.existsByEmail(email)) {
                throw new IllegalStateException("Ja existeix un usuari amb email: " + email);
            }

            Agent agent = new Agent();
            agent.setDni(dni);
            agent.setNom(nom);
            agent.setCognom(cognom);
            agent.setAdreca(adreca);

            agent.setEmail(email);
            agent.setPassword(passwordEncoder.encode("agent123"));
            agent.setRol(Usuaris.Rol.AGENT);
            agent.setEnabled(true);
            agent.setEstatValidacio(Usuaris.EstatValidacio.ACCEPTAT);

            return agentRepository.save(agent);
        });
    }

    private Localitzacio ensureLocalitzacio(
            LocalitzacioRepository repo,
            String codiPostal,
            String nom,
            String adreca,
            String ciutat,
            int capacitat,
            Agent agentAssignat
    ) {
        return repo.findById(codiPostal).map(loc -> {

            if (loc.getAgentAssignat() == null) {
                
                if (agentAssignat.getLocalitzacio() != null) {
                    System.out.println("⚠️ L'agent " + agentAssignat.getDni()
                            + " ja té una localització. No s'assigna a " + codiPostal);
                    return loc; // no tocamos nada
                }

                loc.setAgentAssignat(agentAssignat);
                return repo.save(loc);
            }

            return loc;

        }).orElseGet(() -> {
            Localitzacio loc = new Localitzacio();
            loc.setCodiPostal(codiPostal);
            loc.setNom(nom);
            loc.setAdreca(adreca);
            loc.setCiutat(ciutat);
            loc.setCapacitatVehicles(capacitat);

            
            if (agentAssignat.getLocalitzacio() != null) {
                throw new IllegalStateException("L'agent " + agentAssignat.getDni()
                        + " ja té una localització assignada");
            }

            loc.setAgentAssignat(agentAssignat);
            return repo.save(loc);
        });
    }

    private Vehicle ensureVehicle(
            VehicleRepository vehicleRepo,
            VehicleFotoRepository fotoRepo,
            ResourceLoader resourceLoader,
            String matricula,
            Localitzacio loc,
            String model,
            TipusVehicle tipus,
            int potencia,
            String color,
            BigDecimal preuDia,
            int kmLimit,
            int minDies,
            int maxDies,
            BigDecimal fiansa,
            String staticImgPath
    ) {
        String mat = matricula.toUpperCase();

        Vehicle v = vehicleRepo.findById(mat).orElseGet(() -> {
            Vehicle nv = new Vehicle();
            nv.setMatricula(mat);
            nv.setModel(model);
            nv.setTipus(tipus);
            nv.setPotencia(potencia);
            nv.setColor(color);
            nv.setPreuDia(preuDia);
            nv.setKmLimit(kmLimit);
            nv.setMinDiesLloguer(minDies);
            nv.setMaxDiesLloguer(maxDies);
            nv.setFiansaStandard(fiansa);
            nv.setLocalitzacio(loc);
            nv.setComentariPrivat("Vehicle demo inicial");
            return vehicleRepo.save(nv);
        });

        if (fotoRepo.findFirstByVehicle_Matricula(mat).isEmpty()) {
            String classpathLocation = "classpath:static" + staticImgPath;
            seedFoto(fotoRepo, resourceLoader, v, classpathLocation);
        }

        return v;
    }

    private void seedFoto(
            VehicleFotoRepository fotoRepo,
            ResourceLoader resourceLoader,
            Vehicle vehicle,
            String classpathLocation
    ) {
        try {
            Resource res = resourceLoader.getResource(classpathLocation);

            System.out.println("Intento cargar: " + classpathLocation
                    + " | exists=" + res.exists()
                    + " | readable=" + res.isReadable());

            if (!res.exists() || !res.isReadable()) {
                System.err.println("No se puede leer: " + classpathLocation);
                return;
            }

            try (InputStream is = res.getInputStream()) {
                VehicleFoto foto = new VehicleFoto();
                foto.setVehicle(vehicle);

                String lower = classpathLocation.toLowerCase();
                if (lower.endsWith(".png")) {
                    foto.setContentType("image/png");
                } else if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
                    foto.setContentType("image/jpeg");
                } else {
                    foto.setContentType("application/octet-stream");
                }

                foto.setImageData(is.readAllBytes());
                fotoRepo.save(foto);
            }

        } catch (Exception e) {
            System.err.println("No s'ha pogut carregar la foto seed (" + classpathLocation + ") per "
                    + vehicle.getMatricula() + ": " + e.getMessage());
        }
    }
}
