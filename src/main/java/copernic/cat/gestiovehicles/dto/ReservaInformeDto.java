/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.dto;


import java.math.BigDecimal;
import java.time.LocalDate;


/**
 *
 * @author Oriol
 */
public class ReservaInformeDto {
    private final LocalDate data;  
    private final String vehicle;
    private final String client;
    private final BigDecimal importTotal;

    public ReservaInformeDto(LocalDate data, String vehicle, String client, BigDecimal importTotal) {
        this.data = data;
        this.vehicle = vehicle;
        this.client = client;
        this.importTotal = importTotal;
    }

    public LocalDate getData() {
        return data;
    }

    public String getVehicle() {
        return vehicle;
    }

    public String getClient() {
        return client;
    }

    public BigDecimal getImportTotal() {
        return importTotal;
    }

   
    
}

    