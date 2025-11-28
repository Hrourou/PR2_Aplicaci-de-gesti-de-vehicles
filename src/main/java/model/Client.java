/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package copernic.cat.gestiovehicles.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;

@Document(collection = "clients")
public class Client {



    @Id
    private String dni;  

    private String nom;
    private String cognoms;

    private String documentIdentificacio;
    private LocalDate dataCaducitatDoc;

    private String llicenciaConduir;
    private LocalDate dataCaducitatLlicencia;

    private String numTargetaCredit;

    private String adrecaDomicili;

    private Reputacio reputacio;


    public Client() {}

    public Client(String dni, String nom, String cognoms, String documentIdentificacio,
                  LocalDate dataCaducitatDoc, String llicenciaConduir, LocalDate dataCaducitatLlicencia,
                  String numTargetaCredit, String adrecaDomicili, Reputacio reputacio) {
        this.dni = dni;
        this.nom = nom;
        this.cognoms = cognoms;
        this.documentIdentificacio = documentIdentificacio;
        this.dataCaducitatDoc = dataCaducitatDoc;
        this.llicenciaConduir = llicenciaConduir;
        this.dataCaducitatLlicencia = dataCaducitatLlicencia;
        this.numTargetaCredit = numTargetaCredit;
        this.adrecaDomicili = adrecaDomicili;
        this.reputacio = reputacio;
    }


    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getCognoms() { return cognoms; }
    public void setCognoms(String cognoms) { this.cognoms = cognoms; }

    public String getDocumentIdentificacio() { return documentIdentificacio; }
    public void setDocumentIdentificacio(String documentIdentificacio) { this.documentIdentificacio = documentIdentificacio; }

    public LocalDate getDataCaducitatDoc() { return dataCaducitatDoc; }
    public void setDataCaducitatDoc(LocalDate dataCaducitatDoc) { this.dataCaducitatDoc = dataCaducitatDoc; }

    public String getLlicenciaConduir() { return llicenciaConduir; }
    public void setLlicenciaConduir(String llicenciaConduir) { this.llicenciaConduir = llicenciaConduir; }

    public LocalDate getDataCaducitatLlicencia() { return dataCaducitatLlicencia; }
    public void setDataCaducitatLlicencia(LocalDate dataCaducitatLlicencia) { this.dataCaducitatLlicencia = dataCaducitatLlicencia; }

    public String getNumTargetaCredit() { return numTargetaCredit; }
    public void setNumTargetaCredit(String numTargetaCredit) { this.numTargetaCredit = numTargetaCredit; }

    public String getAdrecaDomicili() { return adrecaDomicili; }
    public void setAdrecaDomicili(String adrecaDomicili) { this.adrecaDomicili = adrecaDomicili; }

    public Reputacio getReputacio() { return reputacio; }
    public void setReputacio(Reputacio reputacio) { this.reputacio = reputacio; }

    @Override
    public String toString() {
        return "Client{" +
                "dni='" + dni + '\'' +
                ", nom='" + nom + '\'' +
                ", cognoms='" + cognoms + '\'' +
                ", documentIdentificacio='" + documentIdentificacio + '\'' +
                ", dataCaducitatDoc=" + dataCaducitatDoc +
                ", llicenciaConduir='" + llicenciaConduir + '\'' +
                ", dataCaducitatLlicencia=" + dataCaducitatLlicencia +
                ", numTargetaCredit='" + numTargetaCredit + '\'' +
                ", adrecaDomicili='" + adrecaDomicili + '\'' +
                ", reputacio=" + reputacio +
                '}';
    }
}
