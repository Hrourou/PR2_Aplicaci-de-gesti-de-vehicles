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

    private final VehicleService service;

    public VehicleController(VehicleService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/vehicles";
    }

    @GetMapping("/nou")
    public String mostrarFormulari(Model model) {
        model.addAttribute("vehicle", new Vehicle());
        return "vehicle-form";
    }

    @PostMapping("/guardar")
    public String guardarVehicle(
            @Valid @ModelAttribute("vehicle") Vehicle vehicle,
            BindingResult result,
            @RequestParam("imageFile") MultipartFile imageFile,
            Model model) {

        if (result.hasErrors()) {
            return "vehicle-form";
        }
        //Forçar les majuscules a la matricula
        vehicle.setMatricula(vehicle.getMatricula().toUpperCase());

        if (vehicleRepository.existsById(vehicle.getMatricula())) {
            model.addAttribute("errorMatricula", "La matrícula ja està registrada");
            return "vehicle-form";
        }

        vehicleRepository.save(vehicle);

        if (!imageFile.isEmpty()) {
            try {
                VehicleFoto foto = new VehicleFoto();

                // Relación con el vehículo
                foto.setVehicle(vehicle);

                // Datos de la imagen
                foto.setContentType(imageFile.getContentType());
                foto.setImageData(imageFile.getBytes());

                vehicleFotoRepository.save(foto);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return "redirect:/vehicles";
    }

    @GetMapping
    public String llistarVehicles(Model model) {
        model.addAttribute("vehicles", vehicleRepository.findAll());
        return "vehicle-list";
    }

    @GetMapping("/{matricula}/foto")
    @ResponseBody
    public ResponseEntity<byte[]> mostrarFoto(@PathVariable String matricula) {
        return vehicleFotoRepository
                .findFirstByVehicle_Matricula(matricula)
                .map(foto -> ResponseEntity.ok()
                .header("Content-Type", foto.getContentType())
                .body(foto.getImageData()))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{matricula}")
    public String veureDetall(@PathVariable String matricula, Model model) {
        Vehicle vehicle = vehicleRepository.findById(matricula.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle no trobat"));
        model.addAttribute("vehicle", vehicle);
        return "vehicle-detail";
    }

    @PostMapping("/{matricula}/eliminar")
    public String eliminarVehicle(@PathVariable String matricula) {

        vehicleRepository.deleteById(matricula.toUpperCase());

        // 🔁 Volver al listado principal
        return "redirect:/vehicles";
    }

}
