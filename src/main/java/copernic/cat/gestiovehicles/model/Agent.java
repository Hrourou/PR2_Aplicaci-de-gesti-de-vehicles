package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;

@Entity
@Table(name = "agents")
public class Agent extends Usuaris {

    @Column(nullable = false)
    private String oficina;

    @Column(nullable = false)
    private boolean actiu = true;
    
    @Column(nullable = false)
    private String dni;

    @Column(nullable = false)
    private String telefon;

    public Agent() {
    }

    public String getOficina() {
        return oficina;
    }

    public void setOficina(String oficina) {
        this.oficina = oficina;
    }

    public boolean isActiu() {
        return actiu;
    }

    public void setActiu(boolean actiu) {
        this.actiu = actiu;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }
}
