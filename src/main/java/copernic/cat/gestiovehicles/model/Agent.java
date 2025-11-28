/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;

@Entity
@Table(name = "agents")
public class Agent extends Usuaris {

    @Column(unique = true, nullable = false)
    private String dni;

    private String telefon;

    public Agent() {
        super();
    }

    public Agent(String nom, String email, String password, Rol rol, String dni, String telefon) {
        super(nom, email, password, rol);
        this.dni = dni;
        this.telefon = telefon;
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
