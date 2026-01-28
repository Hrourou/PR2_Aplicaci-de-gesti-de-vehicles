/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;

import copernic.cat.gestiovehicles.model.EstatIncidencia;
import copernic.cat.gestiovehicles.model.Incidencia;
import copernic.cat.gestiovehicles.model.Vehicle;
import copernic.cat.gestiovehicles.repository.IncidenciaRepository;
import copernic.cat.gestiovehicles.repository.VehicleRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final IncidenciaRepository incidenciaRepository;

    public VehicleService(VehicleRepository vehicleRepository, IncidenciaRepository incidenciaRepository) {
        this.vehicleRepository = vehicleRepository;
        this.incidenciaRepository = incidenciaRepository;
    }

    public Vehicle guardar(Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }

    @Transactional
    public void eliminarVehicleSiEsPermes(String matricula) {

        String mat = matricula.toUpperCase().trim();

        // 1) Bloquear si hay incidencia ABIERTA
        if (incidenciaRepository.existsByVehicle_MatriculaAndEstat(mat, EstatIncidencia.OBERTA)) {
            throw new IllegalStateException("No es pot eliminar el vehicle: té una incidència OBERTA.");
        }

        // 2) Borrar incidencias TANCADES de SQL (ya están en Mongo)
        List<Incidencia> tancades = incidenciaRepository
                .findByVehicle_MatriculaIgnoreCaseAndEstat(mat, EstatIncidencia.TANCADA);

        incidenciaRepository.deleteAll(tancades);

        // 3) Ahora sí, borrar el vehículo
        vehicleRepository.deleteById(mat);
    }

}
