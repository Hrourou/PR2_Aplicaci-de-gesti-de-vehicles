/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;

@Entity
@Table(name = "clients")
public class Client extends Usuaris {

    @Column(unique = true, nullable = false)
    private String dni;

    private String adreca;
    private String tipusLlicencia;
    private boolean esPremium;
    private String numTargetaCredit;

    public Client() {
        super();
    }

    public Client(String nom, String email, String password, Rol rol,
                  String dni, String adreca, String tipusLlicencia,
                  boolean esPremium, String numTargetaCredit) {
        super(nom, email, password, rol);
        this.dni = dni;
        this.adreca = adreca;
        this.tipusLlicencia = tipusLlicencia;
        this.esPremium = esPremium;
        this.numTargetaCredit = numTargetaCredit;
    }

    // Getters i Setters
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getAdreca() { return adreca; }
    public void setAdreca(String adreca) { this.adreca = adreca; }

    public String getTipusLlicencia() { return tipusLlicencia; }
    public void setTipusLlicencia(String tipusLlicencia) { this.tipusLlicencia = tipusLlicencia; }

    public boolean isEsPremium() { return esPremium; }
    public void setEsPremium(boolean esPremium) { this.esPremium = esPremium; }

    public String getNumTargetaCredit() { return numTargetaCredit; }
    public void setNumTargetaCredit(String numTargetaCredit) { this.numTargetaCredit = numTargetaCredit; }
}
