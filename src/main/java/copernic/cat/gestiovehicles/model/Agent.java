/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package copernic.cat.gestiovehicles.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Date;

@Document(collection = "agents")
public class Agent {

    public enum Rol {
        ADMIN,
        AGENT
    }

    @Id
    private String dni;
    private Rol rol;
    private Localitzacio localitzacio;
    private boolean disponibilitat;
    private Date dataAssignacio;
    private String observacions;

    public Agent() {}

    public Agent(String dni, Rol rol, Localitzacio localitzacio,
                 boolean disponibilitat, Date dataAssignacio,
                 String observacions) {
        this.dni = dni;
        this.rol = rol;
        this.localitzacio = localitzacio;
        this.disponibilitat = disponibilitat;
        this.dataAssignacio = dataAssignacio;
        this.observacions = observacions;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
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

    public Date getDataAssignacio() {
        return dataAssignacio;
    }

    public void setDataAssignacio(Date dataAssignacio) {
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
        return "Agent{" +
                "dni='" + dni + '\'' +
                ", rol=" + rol +
                ", localitzacio=" + localitzacio +
                ", disponibilitat=" + disponibilitat +
                ", dataAssignacio=" + dataAssignacio +
                ", observacions='" + observacions + '\'' +
                '}';
    }
}
