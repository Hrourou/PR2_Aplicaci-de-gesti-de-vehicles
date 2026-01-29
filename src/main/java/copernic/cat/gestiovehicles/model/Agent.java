package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;

@Entity
@Table(name = "agents")
public class Agent extends Usuaris {

    private String cognom;
    private String adreca;

    @Column(unique = true, nullable = false)
    private String email;

    @OneToOne(mappedBy = "agentAssignat")
    private Localitzacio localitzacio;

    public Agent() {}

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
