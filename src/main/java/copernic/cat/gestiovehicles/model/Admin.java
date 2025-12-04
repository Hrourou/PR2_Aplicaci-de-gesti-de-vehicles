package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;

@Entity
@Table(name = "administradors")
public class Admin extends Usuari {

    @Column(nullable = false)
    private boolean superAdmin = false;

    public Admin() {}

    public boolean isSuperAdmin() {
        return superAdmin;
    }

    public void setSuperAdmin(boolean superAdmin) {
        this.superAdmin = superAdmin;
    }
}
