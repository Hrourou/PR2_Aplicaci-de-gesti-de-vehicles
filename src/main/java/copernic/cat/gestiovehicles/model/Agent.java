package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;

@Entity
@Table(name = "agents")
public class Agent extends Usuaris {

    @Column(nullable = false)
    private String oficina;

    public Agent() {}

    public String getOficina() {
        return oficina;
    }

    public void setOficina(String oficina) {
        this.oficina = oficina;
    }
}
