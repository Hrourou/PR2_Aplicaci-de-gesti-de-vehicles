package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.Localitzacio;
import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.model.VehicleFoto;
import copernic.cat.gestiovehicles.repository.LocalitzacioRepository;
import copernic.cat.gestiovehicles.repository.VehicleFotoRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/vehicles")
public class VehicleController {

    private final VehicleFotoRepository vehicleFotoRepository;
    private final VehicleRepository vehicleRepository;
    private final LocalitzacioRepository localitzacioRepository;

    public VehicleController(
            VehicleFotoRepository vehicleFotoRepository,
            VehicleRepository vehicleRepository,
            LocalitzacioRepository localitzacioRepository
    ) {
        this.vehicleFotoRepository = vehicleFotoRepository;
        this.vehicleRepository = vehicleRepository;
        this.localitzacioRepository = localitzacioRepository;
    }

    // LISTA
    @GetMapping
    public String llistarVehicles(Model model) {
        model.addAttribute("vehicles", vehicleRepository.findAll());
        return "vehicle-list";
    }

    // FORM NUEVO
    @GetMapping("/nou")
    public String mostrarFormulariNou(Model model) {
        model.addAttribute("vehicle", new Vehicle());
        model.addAttribute("mode", "create");
        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        return "vehicle-form";
    }

    // CREAR
    @PostMapping("/nou")
    public String crearVehicle(
            @Valid @ModelAttribute("vehicle") Vehicle vehicle,
            BindingResult result,
            @RequestParam(value = "localitzacioId", required = false) Long localitzacioId,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            Model model
    ) {
        // 1) Validar selección de localització
        if (localitzacioId == null) {
            result.rejectValue("localitzacio", "NotNull", "La localització és obligatòria");
        }

        if (result.hasErrors()) {
            model.addAttribute("mode", "create");
            model.addAttribute("localitzacions", localitzacioRepository.findAll());
            return "vehicle-form";
        }

        // 2) Normalizar matrícula
        vehicle.setMatricula(vehicle.getMatricula().toUpperCase());

        if (vehicleRepository.existsById(vehicle.getMatricula())) {
            model.addAttribute("mode", "create");
            model.addAttribute("localitzacions", localitzacioRepository.findAll());
            model.addAttribute("errorMatricula", "La matrícula ja està registrada");
            return "vehicle-form";
        }

        // 3) Cargar localització (ya sabemos que no es null)
        Localitzacio loc = localitzacioRepository.findById(localitzacioId)
                .orElseThrow(() -> new IllegalArgumentException("Localització no trobada"));

        // 4) Validar capacidad
        long ocupats = vehicleRepository.countByLocalitzacio_Id(localitzacioId);
        if (ocupats >= loc.getCapacitatVehicles()) {
            model.addAttribute("mode", "create");
            model.addAttribute("localitzacions", localitzacioRepository.findAll());
            model.addAttribute("errorLocalitzacio",
                    "Aquesta localització ja està plena (" + ocupats + "/" + loc.getCapacitatVehicles() + ")");
            return "vehicle-form";
        }

        // 5) Asignar localització y guardar
        vehicle.setLocalitzacio(loc);
        vehicleRepository.save(vehicle);

        // 6) Foto opcional
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                VehicleFoto foto = new VehicleFoto();
                foto.setVehicle(vehicle);
                foto.setContentType(imageFile.getContentType());
                foto.setImageData(imageFile.getBytes());
                vehicleFotoRepository.save(foto);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return "redirect:/vehicles";
    }

    // DETALLE
    @GetMapping("/{matricula}")
    public String veureDetall(@PathVariable String matricula, Model model) {
        Vehicle vehicle = vehicleRepository.findById(matricula.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle no trobat"));
        model.addAttribute("vehicle", vehicle);
        return "vehicle-detail";
    }

    // FOTO
    @GetMapping("/{matricula}/foto")
    @ResponseBody
    public ResponseEntity<byte[]> mostrarFoto(@PathVariable String matricula) {
        return vehicleFotoRepository
                .findFirstByVehicle_Matricula(matricula.toUpperCase())
                .map(foto -> ResponseEntity.ok()
                .header("Content-Type", foto.getContentType())
                .body(foto.getImageData()))
                .orElse(ResponseEntity.notFound().build());
    }

    // FORM EDITAR
    @GetMapping("/{matricula}/editar")
    public String editarVehicle(@PathVariable String matricula, Model model) {
        Vehicle vehicle = vehicleRepository.findById(matricula.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle no trobat"));

        model.addAttribute("vehicle", vehicle);
        model.addAttribute("mode", "edit");
        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        model.addAttribute("selectedLocalitzacioId",
            vehicle.getLocalitzacio() != null ? vehicle.getLocalitzacio().getId() : null);
        return "vehicle-form";
    }

    // GUARDAR EDICIÓN
    @PostMapping("/{matricula}/editar")
    public String guardarEdicio(
            @PathVariable String matricula,
            @Valid @ModelAttribute("vehicle") Vehicle formVehicle,
            BindingResult result,
            @RequestParam(value = "localitzacioId", required = false) Long localitzacioId,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            Model model
    ) {
        // 1) Validar selección localització
        if (localitzacioId == null) {
            result.rejectValue("localitzacio", "NotNull", "La localització és obligatòria");
        }

        if (result.hasErrors()) {
            model.addAttribute("mode", "edit");
            model.addAttribute("localitzacions", localitzacioRepository.findAll());            
            return "vehicle-form";
        }

        Vehicle vehicle = vehicleRepository.findById(matricula.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle no trobat"));

        // 2) Copiar campos editables
        vehicle.setTipus(formVehicle.getTipus());
        vehicle.setColor(formVehicle.getColor());
        vehicle.setPotencia(formVehicle.getPotencia());
        vehicle.setPreuDia(formVehicle.getPreuDia());
        vehicle.setFiansaStandard(formVehicle.getFiansaStandard());
        vehicle.setKmLimit(formVehicle.getKmLimit());
        vehicle.setMinDiesLloguer(formVehicle.getMinDiesLloguer());
        vehicle.setMaxDiesLloguer(formVehicle.getMaxDiesLloguer());
        vehicle.setComentariPrivat(formVehicle.getComentariPrivat());

        // 3) Cambia localització? (protegido por si era null)
        Long currentLocId = (vehicle.getLocalitzacio() != null) ? vehicle.getLocalitzacio().getId() : null;
        boolean cambia = (currentLocId == null) || !currentLocId.equals(localitzacioId);

        if (cambia) {
            Localitzacio nova = localitzacioRepository.findById(localitzacioId)
                    .orElseThrow(() -> new IllegalArgumentException("Localització no trobada"));

            long ocupats = vehicleRepository.countByLocalitzacio_Id(localitzacioId);
            if (ocupats >= nova.getCapacitatVehicles()) {
                model.addAttribute("mode", "edit");
                model.addAttribute("localitzacions", localitzacioRepository.findAll());
                model.addAttribute("errorLocalitzacio",
                        "Aquesta localització ja està plena (" + ocupats + "/" + nova.getCapacitatVehicles() + ")");
                return "vehicle-form";
            }

            vehicle.setLocalitzacio(nova);
        }

        vehicleRepository.save(vehicle);

        // 4) Foto opcional: solo si suben nueva
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                vehicleFotoRepository.findFirstByVehicle_Matricula(matricula.toUpperCase())
                        .ifPresent(vehicleFotoRepository::delete);

                VehicleFoto foto = new VehicleFoto();
                foto.setVehicle(vehicle);
                foto.setContentType(imageFile.getContentType());
                foto.setImageData(imageFile.getBytes());
                vehicleFotoRepository.save(foto);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return "redirect:/vehicles/" + matricula.toUpperCase();
    }

    // ELIMINAR
    @PostMapping("/{matricula}/eliminar")
    public String eliminarVehicle(@PathVariable String matricula) {
        vehicleRepository.deleteById(matricula.toUpperCase());
        return "redirect:/vehicles";
    }
}
