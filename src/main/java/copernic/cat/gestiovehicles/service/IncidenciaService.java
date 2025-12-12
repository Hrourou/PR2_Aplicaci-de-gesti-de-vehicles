/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import copernic.cat.gestiovehicles.model.Incidencia;
import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.repository.IncidenciaRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import java.util.List;
/**
 *
 * @author Achraf
 */


@Service
public class IncidenciaService {

    @Autowired
    private IncidenciaRepository incidenciaRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    public Incidencia altaIncidencia(Incidencia incidencia) {
        return incidenciaRepository.save(incidencia);
    }

    // Traer todos los vehículos para el formulario
    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    // Tipos de incidencias
    public List<String> getTipusIncidencies() {
        return List.of("Mecànica", "Elèctrica", "Cosmètica", "Altres");
    }
}
