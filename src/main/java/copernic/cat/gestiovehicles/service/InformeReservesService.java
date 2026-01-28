/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.service;

import copernic.cat.gestiovehicles.dto.ReservaInformeDto;
import copernic.cat.gestiovehicles.repository.ReservaRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 *
 * @author Oriol
 */
@Service
public class InformeReservesService {

    private final ReservaRepository reservaRepository;

    public InformeReservesService(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    public ResultatInforme obtenirInforme(String clientDni) {

        String filtre = (clientDni != null && !clientDni.isBlank())
                ? clientDni
                : null;

        List<ReservaInformeDto> files
                = reservaRepository.informeReservesPerClient(filtre);

        int totalReserves = files.size();

        BigDecimal totalImport = files.stream()
                .map(ReservaInformeDto::getImportTotal)
                .filter(i -> i != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ResultatInforme(files, totalReserves, totalImport);
    }

    public record ResultatInforme(
            List<ReservaInformeDto> files,
            int totalReserves,
            BigDecimal totalImport) {

    }
    
}

