/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

/**
 *
 * @author orjon
 */
public class RetornReservaDto {

    @NotNull(message = "La data i hora de retorn és obligatòria")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dataHoraRetorn;

    private boolean teDesperfectes;

    @Size(max = 250, message = "Màxim 250 caràcters")
    private String descripcioDesperfectes;

    private boolean imputableClient;

    public LocalDateTime getDataHoraRetorn() {
        return dataHoraRetorn;
    }

    public void setDataHoraRetorn(LocalDateTime dataHoraRetorn) {
        this.dataHoraRetorn = dataHoraRetorn;
    }

    public boolean isTeDesperfectes() {
        return teDesperfectes;
    }

    public void setTeDesperfectes(boolean teDesperfectes) {
        this.teDesperfectes = teDesperfectes;
    }

    public String getDescripcioDesperfectes() {
        return descripcioDesperfectes;
    }

    public void setDescripcioDesperfectes(String descripcioDesperfectes) {
        this.descripcioDesperfectes = descripcioDesperfectes;
    }

    public boolean isImputableClient() {
        return imputableClient;
    }

    public void setImputableClient(boolean imputableClient) {
        this.imputableClient = imputableClient;
    }
    

}
