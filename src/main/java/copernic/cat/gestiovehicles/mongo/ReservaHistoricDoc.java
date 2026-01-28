/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.mongo;

import java.math.BigDecimal;
import java.time.LocalDate;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 *
 * @author Oriol
 */
@Document(collection = "historic_reserves")
public class ReservaHistoricDoc {

    @Id
    private String id;

    private Long reservaId;          // id de la reserva en SQL
    private LocalDate dataInici;
    private LocalDate dataFi;
    private BigDecimal preuFinal;
    private String estat;

    private String vehicleMatricula;
    private String vehicleModel;

    private String clientDni;
    private String clientNom;
    private String clientEmail;

    private LocalDateTime createdAt;

    // getters y setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getReservaId() {
        return reservaId;
    }

    public void setReservaId(Long reservaId) {
        this.reservaId = reservaId;
    }

    public LocalDate getDataInici() {
        return dataInici;
    }

    public void setDataInici(LocalDate dataInici) {
        this.dataInici = dataInici;
    }

    public LocalDate getDataFi() {
        return dataFi;
    }

    public void setDataFi(LocalDate dataFi) {
        this.dataFi = dataFi;
    }

    public BigDecimal getPreuFinal() {
        return preuFinal;
    }

    public void setPreuFinal(BigDecimal preuFinal) {
        this.preuFinal = preuFinal;
    }

    public String getEstat() {
        return estat;
    }

    public void setEstat(String estat) {
        this.estat = estat;
    }

    public String getVehicleMatricula() {
        return vehicleMatricula;
    }

    public void setVehicleMatricula(String vehicleMatricula) {
        this.vehicleMatricula = vehicleMatricula;
    }

    public String getVehicleModel() {
        return vehicleModel;
    }

    public void setVehicleModel(String vehicleModel) {
        this.vehicleModel = vehicleModel;
    }

    public String getClientDni() {
        return clientDni;
    }

    public void setClientDni(String clientDni) {
        this.clientDni = clientDni;
    }

    public String getClientNom() {
        return clientNom;
    }

    public void setClientNom(String clientNom) {
        this.clientNom = clientNom;
    }

    public String getClientEmail() {
        return clientEmail;
    }

    public void setClientEmail(String clientEmail) {
        this.clientEmail = clientEmail;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
