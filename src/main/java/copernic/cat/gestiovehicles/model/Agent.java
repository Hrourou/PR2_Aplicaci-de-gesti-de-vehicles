package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;

@Entity
@Table(name = "agents")
public class Agent extends Usuaris {

    private String cognom;
    private String adreca;
    @Column(nullable = false, unique = true, length = 9)
    private String dni;

    // Relació amb localització (un agent treballa en una localització)
    @ManyToOne
    @JoinColumn(name = "localitzacio_codi_postal", nullable = false)
    private Localitzacio localitzacio;


    public Agent() {
    }

    public String getCognom() {
        return cognom;
    }

    public void setCognom(String cognom) {
        this.cognom = cognom;
    }


    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getAdreca() {
        return adreca;
    }

    public void setAdreca(String adreca) {
        this.adreca = adreca;
    }

    public Localitzacio getLocalitzacio() {
        return localitzacio;
    }

    public void setLocalitzacio(Localitzacio localitzacio) {
        this.localitzacio = localitzacio;
    }


}
