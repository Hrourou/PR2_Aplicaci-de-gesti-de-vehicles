/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.model;

/**
 *
 * @author orjon
 */
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "administradors")
public class Admin extends Usuaris {

    public Admin() {
        super();
    }

    public Admin(String nom, String email, String password, Rol rol) {
        super(nom, email, password, rol);
    }
}