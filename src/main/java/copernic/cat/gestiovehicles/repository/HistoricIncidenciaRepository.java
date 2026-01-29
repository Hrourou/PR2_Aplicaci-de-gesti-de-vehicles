/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package copernic.cat.gestiovehicles.repository;

import copernic.cat.gestiovehicles.model.Incidencia;
import copernic.cat.gestiovehicles.mongo.HistoricIncidencia;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 *
 * @author orjon
 */
public interface HistoricIncidenciaRepository extends MongoRepository<HistoricIncidencia, String> {

    List<HistoricIncidencia> findAllByOrderByDataHoraDesc();

    List<HistoricIncidencia> findByMatriculaIgnoreCaseOrderByDataHoraDesc(String matricula);
}
