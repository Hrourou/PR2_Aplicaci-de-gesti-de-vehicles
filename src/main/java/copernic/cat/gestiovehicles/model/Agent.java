package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;

@Entity
@Table(name = "agents")
@PrimaryKeyJoinColumn(name = "dni")
public class Agent extends Usuaris {

    private String cognom;
    private String adreca;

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
