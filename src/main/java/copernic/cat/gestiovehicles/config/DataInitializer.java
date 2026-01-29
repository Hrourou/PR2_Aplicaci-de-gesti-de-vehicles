package copernic.cat.gestiovehicles.config;

import copernic.cat.gestiovehicles.model.Admin;
import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.model.Agent;
import copernic.cat.gestiovehicles.repository.AgentRepository;
import copernic.cat.gestiovehicles.model.Client;
import copernic.cat.gestiovehicles.model.EstatIncidencia;
import copernic.cat.gestiovehicles.model.EstatReserva;
import copernic.cat.gestiovehicles.model.Incidencia;
import copernic.cat.gestiovehicles.model.Reserva;
import copernic.cat.gestiovehicles.model.TipusVehicle;
import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.model.VehicleFoto;
import copernic.cat.gestiovehicles.repository.ClientRepository;
import copernic.cat.gestiovehicles.repository.IncidenciaRepository;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import copernic.cat.gestiovehicles.repository.ReservaRepository;
import copernic.cat.gestiovehicles.repository.UsuariRepository;
import copernic.cat.gestiovehicles.repository.VehicleFotoRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import copernic.cat.gestiovehicles.service.ClientImageService;
import copernic.cat.gestiovehicles.service.IncidenciaService;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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
            ClientRepository clientRepository,
            PasswordEncoder passwordEncoder,
            LocalitzacioRepository localitzacioRepository,
            VehicleRepository vehicleRepository,
            VehicleFotoRepository vehicleFotoRepository,
            ReservaRepository reservaRepository,
            IncidenciaService incidenciaService,
            IncidenciaRepository incidenciaRepository,
            ClientImageService clientImageService,
            ResourceLoader resourceLoader
    ) {
        return args -> {

            // =========================
            // 1) ADMIN
            // =========================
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

            // =========================
            // 2) AGENTS (mínim 3)
            // =========================
            Agent a1 = ensureAgent(agentRepository, usuariRepository, passwordEncoder,
                    "32346520X", "agent@test.com", "Agent Principal", "Cognom Agent", "Carrer xx de xx");

            Agent a2 = ensureAgent(agentRepository, usuariRepository, passwordEncoder,
                    "30684662V", "agent2@test.com", "Agent 2", "Cognom 2", "Carrer 2");

            Agent a3 = ensureAgent(agentRepository, usuariRepository, passwordEncoder,
                    "72430961M", "agent3@test.com", "Agent 3", "Cognom 3", "Carrer 3");

            // =========================
            // 3) CLIENTS (mínim 3)
            // =========================
            Client c1 = ensureClient(clientRepository, usuariRepository, passwordEncoder,
                    "13724529S", "client@test.com", "Client", "Prova");

            Client c2 = ensureClient(clientRepository, usuariRepository, passwordEncoder,
                    "11111111H", "client2@test.com", "Client2", "Prova2");

            Client c3 = ensureClient(clientRepository, usuariRepository, passwordEncoder,
                    "22222222J", "client3@test.com", "Client3", "Prova3");

            // ✅ DNI + Carnet por client (1 de cada)
            // IMPORTANTE: aquí hay un “enganche” porque depende de cómo lo guardes en Client
            ensureClientDocs(c1, clientRepository, clientImageService, resourceLoader,
                    "/seed/client/dni.jpg", "/seed/client/carnet.jpg");

            ensureClientDocs(c2, clientRepository, clientImageService, resourceLoader,
                    "/seed/client/dni.jpg", "/seed/client/carnet.jpg");

            ensureClientDocs(c3, clientRepository, clientImageService, resourceLoader,
                    "/seed/client/dni.jpg", "/seed/client/carnet.jpg");

            // =========================
            // 4) LOCALITZACIONS (mínim 3)
            // =========================
            Localitzacio l1 = ensureLocalitzacio(localitzacioRepository,
                    "08001", "Barcelona Centre", "Carrer Major 1", "Barcelona", 30, a1);

            Localitzacio l2 = ensureLocalitzacio(localitzacioRepository,
                    "08901", "L'Hospitalet", "Av. del Metro 12", "L'Hospitalet", 30, a2);

            Localitzacio l3 = ensureLocalitzacio(localitzacioRepository,
                    "08201", "Sabadell", "Plaça Nova 3", "Sabadell", 30, a3);

            // =========================
            // 5) VEHICLES (mínim 3 per localització)
            // =========================
            // l1
            Vehicle v1 = ensureVehicle(vehicleRepository, vehicleFotoRepository, resourceLoader, "1111AAA", l1,
                    "Audi A4", TipusVehicle.TURISME, 90, "Negre", BigDecimal.valueOf(35.00), 300, 1, 10, BigDecimal.valueOf(200.00), "/img/audia4.jpg");

            Vehicle v2 = ensureVehicle(vehicleRepository, vehicleFotoRepository, resourceLoader, "1111AAB", l1,
                    "Seat Ibiza", TipusVehicle.TURISME, 75, "Blanc", BigDecimal.valueOf(28.00), 250, 1, 14, BigDecimal.valueOf(180.00), "/img/seatIbiza.jpeg");

            Vehicle v3 = ensureVehicle(vehicleRepository, vehicleFotoRepository, resourceLoader, "1111AAC", l1,
                    "Nissan Qashqai", TipusVehicle.SUV, 120, "Gris", BigDecimal.valueOf(55.00), 400, 1, 7, BigDecimal.valueOf(300.00), "/img/NissanQashqai.jpg");

            // l2
            Vehicle v4 = ensureVehicle(vehicleRepository, vehicleFotoRepository, resourceLoader, "2222BBB", l2,
                    "Volkswagen Golf", TipusVehicle.TURISME, 110, "Negre", BigDecimal.valueOf(45.00), 350, 1, 14, BigDecimal.valueOf(250.00), "/img/golf.jpg");

            Vehicle v5 = ensureVehicle(vehicleRepository, vehicleFotoRepository, resourceLoader, "2222BBC", l2,
                    "Toyota Yaris", TipusVehicle.TURISME, 80, "Vermell", BigDecimal.valueOf(30.00), 250, 2, 12, BigDecimal.valueOf(180.00), "/img/yaris.jpg");

            Vehicle v6 = ensureVehicle(vehicleRepository, vehicleFotoRepository, resourceLoader, "2222BBD", l2,
                    "BMW X1", TipusVehicle.SUV, 140, "Blau", BigDecimal.valueOf(65.00), 450, 1, 10, BigDecimal.valueOf(350.00), "/img/bmwx1.jpg");

            // l3
            Vehicle v7 = ensureVehicle(vehicleRepository, vehicleFotoRepository, resourceLoader, "3333CCC", l3,
                    "Peugeot 3008", TipusVehicle.SUV, 130, "Gris", BigDecimal.valueOf(55.00), 400, 1, 7, BigDecimal.valueOf(350.00), "/img/peugeot3008.jpg");

            Vehicle v8 = ensureVehicle(vehicleRepository, vehicleFotoRepository, resourceLoader, "3333CCD", l3,
                    "Renault Clio", TipusVehicle.TURISME, 85, "Blanc", BigDecimal.valueOf(32.00), 300, 1, 14, BigDecimal.valueOf(200.00), "/img/renaultClio.jpg");

            Vehicle v9 = ensureVehicle(vehicleRepository, vehicleFotoRepository, resourceLoader, "3333CCE", l3,
                    "Kia Sportage", TipusVehicle.SUV, 135, "Negre", BigDecimal.valueOf(60.00), 450, 1, 10, BigDecimal.valueOf(320.00), "/img/kiaSportage.jpg");

            List<Vehicle> totsVehicles = List.of(v1, v2, v3, v4, v5, v6, v7, v8, v9);

            // =========================
            // 6) INCIDÈNCIES (mínim 2 per vehicle)
            // + 2 PDFs + 2 imatges per incidència
            // =========================
            for (Vehicle v : totsVehicles) {
                ensureIncidenciesPerVehicle(
                        incidenciaRepository,
                        vehicleFotoRepository,
                        resourceLoader,
                        vehicleRepository, // ✅
                        incidenciaService, // ✅
                        v,
                        v.getLocalitzacio().getAgentAssignat(),
                        c1
                );
            }

            // =========================
            // 7) RESERVES (mínim 2 per vehicle)
            // =========================
            for (Vehicle v : totsVehicles) {
                ensureReservesPerVehicle(
                        reservaRepository,
                        v,
                        c1,
                        c2
                );
            }

        };
    }

    // =========================================================
    // HELPERS: AGENT / CLIENT / LOCALITZACIO / VEHICLE
    // =========================================================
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

    private Client ensureClient(
            ClientRepository clientRepository,
            UsuariRepository usuariRepository,
            PasswordEncoder passwordEncoder,
            String dni,
            String email,
            String nom,
            String cognoms
    ) {
        Client existing = clientRepository.findById(dni).orElse(null);
        if (existing != null) {
            return existing;
        }

        if (usuariRepository.existsByEmail(email)) {
            // si existe otro usuario con email, evitamos romper el arranque
            return clientRepository.findAll().stream()
                    .filter(c -> email.equalsIgnoreCase(c.getEmail()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Ja existeix un usuari amb email: " + email));
        }

        Client client = new Client();
        client.setDni(dni);
        client.setNumeroIdentificacio(dni);

        client.setNom(nom);
        client.setCognoms(cognoms);
        client.setNacionalitat("Espanya");

        client.setEmail(email);
        client.setPassword(passwordEncoder.encode("12345678"));
        client.setRol(Usuaris.Rol.CLIENT);

        client.setEnabled(true);
        client.setEstatValidacio(Usuaris.EstatValidacio.ACCEPTAT);

        client.setTelefon("60000000" + (int) (Math.random() * 9));

        // CAMPOS obligatorios que ya usabas
        client.setNumeroTargeta("4111111111111111");
        client.setTipusLlicencia("B");
        client.setCaducitatLlicencia(LocalDate.now().plusYears(5));
        client.setCaducitatDocument(LocalDate.now().plusYears(10));
        client.setAdrecaDomicili("Carrer de prova 123, Barcelona");

        return clientRepository.save(client);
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
                    return loc;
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
            nv.setActiu(true);
            nv.setDisponible(true);
            return vehicleRepo.save(nv);
        });

        if (fotoRepo.findFirstByVehicle_Matricula(mat).isEmpty()) {
            String classpathLocation = "classpath:static" + staticImgPath;
            seedBinaryAsVehicleFoto(fotoRepo, resourceLoader, v, null, classpathLocation);
        }

        return v;
    }

    // =========================================================
    // CLIENT DOCS (DNI + Carnet) — ADAPTAR según tu modelo
    // =========================================================
    private void ensureClientDocs(
            Client client,
            ClientRepository clientRepository,
            ClientImageService clientImageService,
            ResourceLoader resourceLoader,
            String dniImgPath,
            String carnetImgPath
    ) {
        // Si ya están los 2 ids, no hacemos nada
        boolean teDni = client.getDniImageId() != null && !client.getDniImageId().isBlank();
        boolean teLic = client.getLlicenciaImageId() != null && !client.getLlicenciaImageId().isBlank();
        if (teDni && teLic) {
            return;
        }

        try {
            String dniLoc = "classpath:static" + dniImgPath;       // ej: /seed/client/dni.jpg
            String licLoc = "classpath:static" + carnetImgPath;    // ej: /seed/client/carnet.jpg

            Resource dniRes = resourceLoader.getResource(dniLoc);
            Resource licRes = resourceLoader.getResource(licLoc);

            if (!dniRes.exists() || !dniRes.isReadable()) {
                System.err.println("❌ No se puede leer DNI seed: " + dniLoc);
                return;
            }
            if (!licRes.exists() || !licRes.isReadable()) {
                System.err.println("❌ No se puede leer Carnet seed: " + licLoc);
                return;
            }

            byte[] dniBytes;
            byte[] licBytes;

            try (InputStream is = dniRes.getInputStream()) {
                dniBytes = is.readAllBytes();
            }
            try (InputStream is = licRes.getInputStream()) {
                licBytes = is.readAllBytes();
            }

            // ContentType por extensión (simple y suficiente)
            String dniCt = guessContentType(dniImgPath);
            String licCt = guessContentType(carnetImgPath);

            if (!teDni) {
                String dniId = clientImageService.saveImage(dniBytes, dniCt);
                client.setDniImageId(dniId);
            }

            if (!teLic) {
                String licId = clientImageService.saveImage(licBytes, licCt);
                client.setLlicenciaImageId(licId);
            }

            clientRepository.save(client);

        } catch (Exception e) {
            System.err.println("❌ Error seed docs client " + client.getDni() + ": " + e.getMessage());
        }
    }

    private String guessContentType(String path) {
        String p = path.toLowerCase();
        if (p.endsWith(".png")) {
            return "image/png";
        }
        if (p.endsWith(".jpg") || p.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (p.endsWith(".webp")) {
            return "image/webp";
        }
        return "application/octet-stream";
    }

    // =========================================================
    // INCIDÈNCIES: 2 por vehículo + 2pdf + 2img por incidencia
    // =========================================================
    private void ensureIncidenciesPerVehicle(
            IncidenciaRepository incidenciaRepository,
            VehicleFotoRepository vehicleFotoRepository,
            ResourceLoader resourceLoader,
            VehicleRepository vehicleRepository,
            IncidenciaService incidenciaService,
            Vehicle vehicle,
            Agent agent,
            Client client
    ) {
        List<Incidencia> existents = incidenciaRepository.findByVehicleOrderByCreatedAtDesc(vehicle);
        if (existents != null && existents.size() >= 2) {
            return;
        }

        int jaCreats = (existents == null) ? 0 : existents.size();

        for (int i = jaCreats; i < 2; i++) {

            boolean volemOberta = (i == 0); // 1ª OBERTA, 2ª la cerraremos via service

            // =========================
            // 1) INCIDÈNCIA OBERTA (SQL)
            // =========================
            if (volemOberta) {
                Incidencia inc = new Incidencia();
                inc.setVehicle(vehicle);
                inc.setAgent(agent);
                inc.setClient(client);
                inc.setClientDni(client != null ? client.getDni() : null);

                inc.setDescripcio("Incidència seed OBERTA del vehicle " + vehicle.getMatricula());
                inc.setImputableClient(true);
                inc.setEstat(EstatIncidencia.OBERTA);
                inc.setDataInici(LocalDateTime.now().minusDays(2));
                inc.setDataFi(null);
                inc.setCost(null);

                Incidencia guardada = incidenciaRepository.save(inc);

                // adjuntos (2img + 2pdf)
                seedBinaryAsVehicleFoto(vehicleFotoRepository, resourceLoader, vehicle, guardada, "classpath:static/seed/incidencies/img1.jpg");
                seedBinaryAsVehicleFoto(vehicleFotoRepository, resourceLoader, vehicle, guardada, "classpath:static/seed/incidencies/img2.jpg");
                seedBinaryAsVehicleFoto(vehicleFotoRepository, resourceLoader, vehicle, guardada, "classpath:static/seed/incidencies/doc1.pdf");
                seedBinaryAsVehicleFoto(vehicleFotoRepository, resourceLoader, vehicle, guardada, "classpath:static/seed/incidencies/doc2.pdf");

                // si tu regla dice que una OBERTA bloquea:
                vehicle.setDisponible(false);
                vehicleRepository.save(vehicle);

                continue;
            }

            // ==========================================
            // 2) INCIDÈNCIA QUE ACABARÀ EN MONGO (TANCADA)
            // ==========================================
            // La creamos OBERTA en SQL, metemos adjuntos, y la cerramos con el service
            Incidencia inc2 = new Incidencia();
            inc2.setVehicle(vehicle);
            inc2.setAgent(agent);
            inc2.setClient(client);
            inc2.setClientDni(client != null ? client.getDni() : null);

            inc2.setDescripcio("Incidència seed TANCADA (històric) del vehicle " + vehicle.getMatricula());
            inc2.setImputableClient(false);
            inc2.setEstat(EstatIncidencia.OBERTA);
            inc2.setDataInici(LocalDateTime.now().minusDays(10));
            inc2.setDataFi(null);
            inc2.setCost(null);

            Incidencia guardada2 = incidenciaRepository.save(inc2);

            // adjuntos antes de cerrar
            seedBinaryAsVehicleFoto(vehicleFotoRepository, resourceLoader, vehicle, guardada2, "classpath:static/seed/incidencies/img1.jpg");
            seedBinaryAsVehicleFoto(vehicleFotoRepository, resourceLoader, vehicle, guardada2, "classpath:static/seed/incidencies/img2.jpg");
            seedBinaryAsVehicleFoto(vehicleFotoRepository, resourceLoader, vehicle, guardada2, "classpath:static/seed/incidencies/doc1.pdf");
            seedBinaryAsVehicleFoto(vehicleFotoRepository, resourceLoader, vehicle, guardada2, "classpath:static/seed/incidencies/doc2.pdf");

            // CERRAR usando tu lógica real (esto copia a Mongo y (si tú lo haces) borra de SQL)
            incidenciaService.tancarIncidencia(guardada2.getId());
        }
    }

    // =========================================================
    // RESERVES: 2 por vehículo (las dejamos ACTIVA o RETORNADA para no romper)
    // =========================================================
    private void ensureReservesPerVehicle(
            ReservaRepository reservaRepository,
            Vehicle vehicle,
            Client c1,
            Client c2
    ) {
        List<Reserva> exist = reservaRepository.findByVehicle_MatriculaIgnoreCase(vehicle.getMatricula());
        if (exist != null && exist.size() >= 2) {
            return;
        }

        // Reserva 1 (RETORNADA)
        if (exist == null || exist.size() < 1) {
            Reserva r1 = new Reserva();
            r1.setVehicle(vehicle);
            r1.setClient(c1);
            r1.setDataInici(LocalDate.now().minusDays(20));
            r1.setDataFi(LocalDate.now().minusDays(18));
            r1.setPreuFinal(vehicle.getPreuDia().multiply(BigDecimal.valueOf(2)));
            r1.setEstat(EstatReserva.RETORNADA);
            reservaRepository.save(r1);
        }

        // Reserva 2 (ACTIVA en futuro cercano)
        if (exist == null || exist.size() < 2) {
            Reserva r2 = new Reserva();
            r2.setVehicle(vehicle);
            r2.setClient(c2);
            r2.setDataInici(LocalDate.now().plusDays(5));
            r2.setDataFi(LocalDate.now().plusDays(7));
            r2.setPreuFinal(vehicle.getPreuDia().multiply(BigDecimal.valueOf(2)));
            r2.setEstat(EstatReserva.ACTIVA);
            reservaRepository.save(r2);
        }
    }

    // =========================================================
    // SEED FILES (VehicleFoto)
    // =========================================================
    private void seedBinaryAsVehicleFoto(
            VehicleFotoRepository fotoRepo,
            ResourceLoader resourceLoader,
            Vehicle vehicle,
            Incidencia incidenciaOrNull,
            String classpathLocation
    ) {
        try {
            Resource res = resourceLoader.getResource(classpathLocation);
            if (!res.exists() || !res.isReadable()) {
                System.err.println("⚠️ No es pot llegir seed: " + classpathLocation);
                return;
            }

            try (InputStream is = res.getInputStream()) {
                VehicleFoto f = new VehicleFoto();
                f.setVehicle(vehicle);
                if (incidenciaOrNull != null) {
                    f.setIncidencia(incidenciaOrNull);
                }

                String lower = classpathLocation.toLowerCase();
                if (lower.endsWith(".png")) {
                    f.setContentType("image/png");
                } else if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
                    f.setContentType("image/jpeg");
                } else if (lower.endsWith(".pdf")) {
                    f.setContentType("application/pdf");
                } else {
                    f.setContentType("application/octet-stream");
                }

                f.setImageData(is.readAllBytes());
                fotoRepo.save(f);
            }

        } catch (Exception e) {
            System.err.println("❌ Error seed fitxer (" + classpathLocation + ") vehicle=" + vehicle.getMatricula()
                    + ": " + e.getMessage());
        }
    }
}
