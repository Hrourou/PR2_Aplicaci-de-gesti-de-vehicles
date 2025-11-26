/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package copernic.cat.gestiovehicles.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.util.Date;

@MappedSuperclass  // Marca la clase para que otras clases hereden sus campos
public abstract class Usuari {

    @Id
    private String dni; // PK

    private String nom;
    private String cognoms;
    private String usuari;
    private String contrasenya;
    private String correuElectronic;
    private String telefon;
    private Date dataAlta;

    // Constructor vacío para JPA
    public Usuari() {
    }

    // Constructor completo
    public Usuari(String dni, String nom, String cognoms, String usuari, String contrasenya,
                  String correuElectronic, String telefon, Date dataAlta) {
        this.dni = dni;
        this.nom = nom;
        this.cognoms = cognoms;
        this.usuari = usuari;
        this.contrasenya = contrasenya;
        this.correuElectronic = correuElectronic;
        this.telefon = telefon;
        this.dataAlta = dataAlta;
    }

    // Getters y setters
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getCognoms() { return cognoms; }
    public void setCognoms(String cognoms) { this.cognoms = cognoms; }

    public String getUsuari() { return usuari; }
    public void setUsuari(String usuari) { this.usuari = usuari; }

    public String getContrasenya() { return contrasenya; }
    public void setContrasenya(String contrasenya) { this.contrasenya = contrasenya; }

    public String getCorreuElectronic() { return correuElectronic; }
    public void setCorreuElectronic(String correuElectronic) { this.correuElectronic = correuElectronic; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public Date getDataAlta() { return dataAlta; }
    public void setDataAlta(Date dataAlta) { this.dataAlta = dataAlta; }
}