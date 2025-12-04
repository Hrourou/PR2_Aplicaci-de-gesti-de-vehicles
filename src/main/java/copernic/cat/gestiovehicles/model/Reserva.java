/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "reserves")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReserva;

    private LocalDate dataRecollida;
    private LocalTime horaRecollida;
    private String ubicacioRecollida;

    private LocalDate dataRetorn;
    private LocalTime horaRetorn;
    private String ubicacioRetorn;

    private Boolean milloraAsseguranca;

    @Enumerated(EnumType.STRING)
    private EstatReserva estat;

    public Reserva() {}

    public Reserva(LocalDate dataRecollida, LocalTime horaRecollida, String ubicacioRecollida,
                   LocalDate dataRetorn, LocalTime horaRetorn, String ubicacioRetorn,
                   Boolean milloraAsseguranca, EstatReserva estat) {
        this.dataRecollida = dataRecollida;
        this.horaRecollida = horaRecollida;
        this.ubicacioRecollida = ubicacioRecollida;
        this.dataRetorn = dataRetorn;
        this.horaRetorn = horaRetorn;
        this.ubicacioRetorn = ubicacioRetorn;
        this.milloraAsseguranca = milloraAsseguranca;
        this.estat = estat;
    }

    public Long getIdReserva() {
        return idReserva;
    }

    public void setIdReserva(Long idReserva) {
        this.idReserva = idReserva;
    }

    public LocalDate getDataRecollida() {
        return dataRecollida;
    }

    public void setDataRecollida(LocalDate dataRecollida) {
        this.dataRecollida = dataRecollida;
    }

    public LocalTime getHoraRecollida() {
        return horaRecollida;
    }

    public void setHoraRecollida(LocalTime horaRecollida) {
        this.horaRecollida = horaRecollida;
    }

    public String getUbicacioRecollida() {
        return ubicacioRecollida;
    }

    public void setUbicacioRecollida(String ubicacioRecollida) {
        this.ubicacioRecollida = ubicacioRecollida;
    }

    public LocalDate getDataRetorn() {
        return dataRetorn;
    }

    public void setDataRetorn(LocalDate dataRetorn) {
        this.dataRetorn = dataRetorn;
    }

    public LocalTime getHoraRetorn() {
        return horaRetorn;
    }

    public void setHoraRetorn(LocalTime horaRetorn) {
        this.horaRetorn = horaRetorn;
    }

    public String getUbicacioRetorn() {
        return ubicacioRetorn;
    }

    public void setUbicacioRetorn(String ubicacioRetorn) {
        this.ubicacioRetorn = ubicacioRetorn;
    }

    public Boolean getMilloraAsseguranca() {
        return milloraAsseguranca;
    }

    public void setMilloraAsseguranca(Boolean milloraAsseguranca) {
        this.milloraAsseguranca = milloraAsseguranca;
    }

    public EstatReserva getEstat() {
        return estat;
    }

    public void setEstat(EstatReserva estat) {
        this.estat = estat;
    }

    @Override
    public String toString() {
        return "Reserva{" +
                "idReserva=" + idReserva +
                ", dataRecollida=" + dataRecollida +
                ", horaRecollida=" + horaRecollida +
                ", ubicacioRecollida='" + ubicacioRecollida + '\'' +
                ", dataRetorn=" + dataRetorn +
                ", horaRetorn=" + horaRetorn +
                ", ubicacioRetorn='" + ubicacioRetorn + '\'' +
                ", milloraAsseguranca=" + milloraAsseguranca +
                ", estat=" + estat +
                '}';
    }
}