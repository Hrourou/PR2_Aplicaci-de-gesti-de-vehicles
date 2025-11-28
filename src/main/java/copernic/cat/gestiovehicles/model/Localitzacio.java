/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package copernic.cat.gestiovehicles.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "localitzacions")
public class Localitzacio {

    @Id
    private String codiPostal; 
    private String nom;
    private String adreça;
    private String ciutat;
    private String telefonContacte;
    private String emailContacte;
    private Integer capacitatVehicles;
    private String observacions;


    public Localitzacio() {}

    public Localitzacio(String codiPostal, String nom, String adreça, String ciutat, String telefonContacte,
                        String emailContacte, Integer capacitatVehicles, String observacions) {
        this.codiPostal = codiPostal;
        this.nom = nom;
        this.adreça = adreça;
        this.ciutat = ciutat;
        this.telefonContacte = telefonContacte;
        this.emailContacte = emailContacte;
        this.capacitatVehicles = capacitatVehicles;
        this.observacions = observacions;
    }

    public String getCodiPostal() {
        return codiPostal;
    }

    public void setCodiPostal(String codiPostal) {
        this.codiPostal = codiPostal;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getAdreça() {
        return adreça;
    }

    public void setAdreça(String adreça) {
        this.adreça = adreça;
    }

    public String getCiutat() {
        return ciutat;
    }

    public void setCiutat(String ciutat) {
        this.ciutat = ciutat;
    }

    public String getTelefonContacte() {
        return telefonContacte;
    }

    public void setTelefonContacte(String telefonContacte) {
        this.telefonContacte = telefonContacte;
    }

    public String getEmailContacte() {
        return emailContacte;
    }

    public void setEmailContacte(String emailContacte) {
        this.emailContacte = emailContacte;
    }

    public Integer getCapacitatVehicles() {
        return capacitatVehicles;
    }

    public void setCapacitatVehicles(Integer capacitatVehicles) {
        this.capacitatVehicles = capacitatVehicles;
    }

    public String getObservacions() {
        return observacions;
    }

    public void setObservacions(String observacions) {
        this.observacions = observacions;
    }

    @Override
    public String toString() {
        return "Localitzacio{" +
                "codiPostal='" + codiPostal + '\'' +
                ", nom='" + nom + '\'' +
                ", adreça='" + adreça + '\'' +
                ", ciutat='" + ciutat + '\'' +
                ", telefonContacte='" + telefonContacte + '\'' +
                ", emailContacte='" + emailContacte + '\'' +
                ", capacitatVehicles=" + capacitatVehicles +
                ", observacions='" + observacions + '\'' +
                '}';
    }
}
