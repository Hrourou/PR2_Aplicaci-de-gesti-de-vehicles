/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.controller;

import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.model.VehicleFoto;
import copernic.cat.gestiovehicles.repository.VehicleFotoRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import copernic.cat.gestiovehicles.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/vehicles")
public class VehicleController {

    @Autowired
    private VehicleFotoRepository vehicleFotoRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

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
        return "vehicle-form";
    }

    // CREAR
    @PostMapping("/nou")
    public String crearVehicle(
            @Valid @ModelAttribute("vehicle") Vehicle vehicle,
            BindingResult result,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("mode", "create");
            return "vehicle-form";
        }

        vehicle.setMatricula(vehicle.getMatricula().toUpperCase());

        if (vehicleRepository.existsById(vehicle.getMatricula())) {
            model.addAttribute("mode", "create");
            model.addAttribute("errorMatricula", "La matrícula ja està registrada");
            return "vehicle-form";
        }

        vehicleRepository.save(vehicle);

        // Guardar foto si viene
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
        return "vehicle-form";
    }

    // GUARDAR EDICIÓN (manteniendo foto si no subes nueva)
    @PostMapping("/{matricula}/editar")
    public String guardarEdicio(
            @PathVariable String matricula,
            @Valid @ModelAttribute("vehicle") Vehicle formVehicle,
            BindingResult result,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("mode", "edit");
            return "vehicle-form";
        }

        Vehicle vehicle = vehicleRepository.findById(matricula.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle no trobat"));

        vehicle.setTipus(formVehicle.getTipus());
        vehicle.setColor(formVehicle.getColor());
        vehicle.setPotencia(formVehicle.getPotencia());
        vehicle.setPreuDia(formVehicle.getPreuDia());
        vehicle.setFiansaStandard(formVehicle.getFiansaStandard());
        vehicle.setKmLimit(formVehicle.getKmLimit());
        vehicle.setMinDiesLloguer(formVehicle.getMinDiesLloguer());
        vehicle.setMaxDiesLloguer(formVehicle.getMaxDiesLloguer());
        vehicle.setComentariPrivat(formVehicle.getComentariPrivat());

        vehicleRepository.save(vehicle);

        // Solo si sube imagen nueva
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
