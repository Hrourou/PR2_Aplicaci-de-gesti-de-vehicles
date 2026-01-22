/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.dto;

import copernic.cat.gestiovehicles.validation.DataHoraNoPassada;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 *
 * @author orjon
 */
public class LliuramentReservaDto {

    @NotNull(message = "La data i hora són obligatòries")
    @DataHoraNoPassada
    private LocalDateTime dataHora;

    @NotBlank(message = "La descripció és obligatòria")
    @Size(max = 250, message = "La descripció no pot superar 250 caràcters")
    private String descripcio;

    @AssertTrue(message = "La data de lliurament no pot ser posterior a l'any 2060")
    public boolean isDataHoraValida() {
        if (dataHora == null) {
            return true;
        }
        return dataHora.getYear() <= 2060;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getDescripcio() {
        return descripcio;
    }

    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio;
    }

}
