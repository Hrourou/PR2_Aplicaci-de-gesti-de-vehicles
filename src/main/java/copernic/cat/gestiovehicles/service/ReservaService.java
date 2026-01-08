/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;
import copernic.cat.gestiovehicles.model.Reserva;
import copernic.cat.gestiovehicles.repository.ReservaRepository;
import java.util.List;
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

    //  Listar solo reservas activas
    public List<Reserva> llistarActives() {
        return reservaRepository.findByEstat(Reserva.EstatReserva.ACTIVA);
    }

    //  Anular reserva (se cambia el estado)
    public void anular(Long id) {
        Reserva reserva = reservaRepository.findById(id).orElse(null);
        if (reserva != null) {
            reserva.setEstat(Reserva.EstatReserva.CANCELADA);
            reservaRepository.save(reserva);
        }
    }
    // Listar reservas canceladas
public List<Reserva> llistarCancelades() {
    return reservaRepository.findByEstat(Reserva.EstatReserva.CANCELADA);
}

// Reactivar reserva
public void reactivar(Long id) {
    Reserva reserva = reservaRepository.findById(id).orElse(null);
    if (reserva != null) {
        reserva.setEstat(Reserva.EstatReserva.ACTIVA);
        reservaRepository.save(reserva);
    }
}

}
