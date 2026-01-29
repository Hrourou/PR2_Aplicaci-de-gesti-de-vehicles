/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package copernic.cat.gestiovehicles.mongo;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 *
 * @author Oriol
 */
public interface ReservaHistoricMongoRepository extends MongoRepository<ReservaHistoricDoc, String> {

    Optional<ReservaHistoricDoc> findByReservaId(Long reservaId);

    boolean existsByReservaId(Long reservaId);
}
