/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;
import copernic.cat.gestiovehicles.model.Reserva;
import copernic.cat.gestiovehicles.repository.ReservaRepository;
import org.springframework.stereotype.Service;
/**
 *
 * @author HAMZA
 */
@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;

    public ReservaService(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    // Alta de reserva
    public Reserva guardar(Reserva reserva) {
        reserva.setEstat(Reserva.EstatReserva.ACTIVA);
        return reservaRepository.save(reserva);
    }
}