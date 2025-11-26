/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package copernic.cat.gestiovehicles.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

public class Agent {

    public enum Rol {
        ADMIN,
        AGENT
    }


    private String DNI;                 
    private Rol rol;                       
    private Localitzacio localitzacio;   
    private boolean disponibilitat;      
    private java.util.Date dataAssignacio;
    private String observacions;  


    public Agent(String DNI, Rol rol, Localitzacio localitzacio,
                 boolean disponibilitat, java.util.Date dataAssignacio,
                 String observacions) {
        this.DNI = DNI;
        this.rol = rol;
        this.localitzacio = localitzacio;
        this.disponibilitat = disponibilitat;
        this.dataAssignacio = dataAssignacio;
        this.observacions = observacions;
    }

    public String getDNI() {
        return DNI;
    }

    public void setDNI(String DNI) {
        this.DNI = DNI;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public Localitzacio getLocalitzacio() {
        return localitzacio;
    }

    public void setLocalitzacio(Localitzacio localitzacio) {
        this.localitzacio = localitzacio;
    }

    public boolean isDisponibilitat() {
        return disponibilitat;
    }

    public void setDisponibilitat(boolean disponibilitat) {
        this.disponibilitat = disponibilitat;
    }

    public java.util.Date getDataAssignacio() {
        return dataAssignacio;
    }

    public void setDataAssignacio(java.util.Date dataAssignacio) {
        this.dataAssignacio = dataAssignacio;
    }

    public String getObservacions() {
        return observacions;
    }

    public void setObservacions(String observacions) {
        this.observacions = observacions;
    }

    @Override
    public String toString() {
        return "Agent {" +
                "DNI='" + DNI + '\'' +
                ", rol=" + rol +
                ", localitzacio=" + localitzacio +
                ", disponibilitat=" + disponibilitat +
                ", dataAssignacio=" + dataAssignacio +
                ", observacions='" + observacions + '\'' +
                '}';
    }
}