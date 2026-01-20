package copernic.cat.gestiovehicles.config;

/**
 *
 * @author bharr
 */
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
import java.util.ArrayList;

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
                admin.setDni("00000000A");
                admin.setEnabled(true);
                admin.setEstatValidacio(Usuaris.EstatValidacio.ACCEPTAT);
                admin.setNom("Administrador");
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode("12345678"));
                admin.setRol(Usuaris.Rol.ADMIN);
                admin.setSuperAdmin(true);
                usuariRepository.save(admin);
            }
            // AGENT
            String agentDni = "12345678A";
            String agentEmail = "agent@test.com";

            // Comprobamos por DNI (ID) para evitar el error de Duplicate Key
            if (!agentRepository.existsById(agentDni) && !usuariRepository.existsByEmail(agentEmail)) {

                Localitzacio loc = ensureLocalitzacio(
                        localitzacioRepository,
                        "08001", "Barcelona Centre", "Carrer Major 1", "Barcelona", 10
                );

                Agent agent = new Agent();
                agent.setNom("Agent Principal");
                agent.setEmail(agentEmail);
                agent.setPassword(passwordEncoder.encode("agent123"));
                agent.setRol(Usuaris.Rol.AGENT);
                agent.setEnabled(true);
                agent.setEstatValidacio(Usuaris.EstatValidacio.ACCEPTAT);
                agent.setDni(agentDni); // Usamos la variable definida arriba
                agent.setCognom("Cognom Agent"); // He cambiado esto, tenías el DNI repetido en el apellido
                agent.setAdreca("Carrer xx de xx");
                agent.setLocalitzacio(loc);

                agentRepository.save(agent);
                System.out.println("✅ Agente creado: " + agentDni);
            } else {
                System.out.println("ℹ️ El Agente ya existe, saltando creación.");
            }

            // CLIENT
            if (usuariRepository.findByEmail("client@test.com") == null) {
                Client client = new Client();

                String dniClient = "12345678Z";

                client.setDni(dniClient);
                client.setNumeroIdentificacio(dniClient);

                client.setNom("Client");               
                client.setCognoms("Prova");            
                client.setNacionalitat("Espanyola");   

                client.setEmail("client@test.com");
                client.setPassword(passwordEncoder.encode("12345678")); // pon 8+ si quieres evitar líos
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

            // 2) LOCALITZACIONS
            Localitzacio l1 = ensureLocalitzacio(localitzacioRepository,
                    "08001", "Barcelona Centre", "Carrer Major 1", "Barcelona", 10);

            Localitzacio l2 = ensureLocalitzacio(localitzacioRepository,
                    "08901", "L'Hospitalet", "Av. del Metro 12", "L'Hospitalet de Llobregat", 8);

            Localitzacio l3 = ensureLocalitzacio(localitzacioRepository,
                    "08201", "Sabadell", "Plaça Nova 3", "Sabadell", 6);

            // 3) VEHICLES + FOTO seed (desde resources/static/img)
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

    private Localitzacio ensureLocalitzacio(
            LocalitzacioRepository repo,
            String codiPostal,
            String nom,
            String adreca,
            String ciutat,
            int capacitat
    ) {
        return repo.findById(codiPostal).orElseGet(() -> {
            Localitzacio loc = new Localitzacio();
            loc.setCodiPostal(codiPostal);
            loc.setNom(nom);
            loc.setAdreca(adreca);
            loc.setCiutat(ciutat);
            loc.setCapacitatVehicles(capacitat);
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

        // 1) Crear o recuperar vehicle
        Vehicle v = vehicleRepo.findById(mat).orElseGet(() -> {
            Vehicle nv = new Vehicle();
            nv.setMatricula(mat);
            nv.setModel(model);          //  NUEVO CAMPO MODEL
            nv.setTipus(tipus);          //  ENUM TipusVehicle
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

        // 2) Si NO tiene foto en BD, seed desde resources
        if (fotoRepo.findFirstByVehicle_Matricula(mat).isEmpty()) {
            String classpathLocation = "classpath:static" + staticImgPath;
            // "/img/audia4.jpg" -> "classpath:static/img/audia4.jpg"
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

                // contentType por extensión (simple)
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
