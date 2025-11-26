/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package copernic.cat.gestiovehicles.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "vehicles") 
public class Vehicle {

    @Id
    private String matricula;  
    private TipusVehicle tTipusVehicle;
    private Boolean disponibilitat;


    public Vehicle() {}


    public Vehicle(String matricula, TipusVehicle tTipusVehicle, Boolean disponibilitat) {
        this.matricula = matricula;
        this.tTipusVehicle = tTipusVehicle;
        this.disponibilitat = disponibilitat;
    }


    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public TipusVehicle getTTipusVehicle() {
        return tTipusVehicle;
    }

    public void setTTipusVehicle(TipusVehicle tTipusVehicle) {
        this.tTipusVehicle = tTipusVehicle;
    }

    public Boolean getDisponibilitat() {
        return disponibilitat;
    }

    public void setDisponibilitat(Boolean disponibilitat) {
        this.disponibilitat = disponibilitat;
    }

    @Override
    public String toString() {
        return "Vehicle{" +
                "matricula='" + matricula + '\'' +
                ", tTipusVehicle=" + tTipusVehicle +
                ", disponibilitat=" + disponibilitat +
                '}';
    }
}