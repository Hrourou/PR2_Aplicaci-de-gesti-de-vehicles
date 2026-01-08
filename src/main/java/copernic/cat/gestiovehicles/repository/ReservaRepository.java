/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.repository;

import copernic.cat.gestiovehicles.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
/**
 *
 * @author HAMZA
 */
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // Listar solo reservas activas
    List<Reserva> findByEstat(Reserva.EstatReserva estat);
}
