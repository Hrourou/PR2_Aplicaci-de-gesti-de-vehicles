/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package copernic.cat.gestiovehicles.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class Usuari {

    @Id
    private String dni;

    private String documentIdentificacio;
    private LocalDate dataCaducitatDoc;
    private String llicenciaConduir;
    private LocalDate dataCaducitatLlicencia;
    private String numTargetaCredit;
    private String adrecaDomicili;

    @Enumerated(EnumType.STRING)
    private Reputacio reputacio;


    public Usuari() { 
    }


    public Usuari(String dni,
                  String documentIdentificacio, LocalDate dataCaducitatDoc,
                  String llicenciaConduir, LocalDate dataCaducitatLlicencia,
                  String numTargetaCredit, String adrecaDomicili,
                  Reputacio reputacio) {

        this.dni = dni;
        this.documentIdentificacio = documentIdentificacio;
        this.dataCaducitatDoc = dataCaducitatDoc;
        this.llicenciaConduir = llicenciaConduir;
        this.dataCaducitatLlicencia = dataCaducitatLlicencia;
        this.numTargetaCredit = numTargetaCredit;
        this.adrecaDomicili = adrecaDomicili;
        this.reputacio = reputacio;
    }


    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getDocumentIdentificacio() {
        return documentIdentificacio;
    }

    public void setDocumentIdentificacio(String documentIdentificacio) {
        this.documentIdentificacio = documentIdentificacio;
    }

    public LocalDate getDataCaducitatDoc() {
        return dataCaducitatDoc;
    }

    public void setDataCaducitatDoc(LocalDate dataCaducitatDoc) {
        this.dataCaducitatDoc = dataCaducitatDoc;
    }

    public String getLlicenciaConduir() {
        return llicenciaConduir;
    }

    public void setLlicenciaConduir(String llicenciaConduir) {
        this.llicenciaConduir = llicenciaConduir;
    }

    public LocalDate getDataCaducitatLlicencia() {
        return dataCaducitatLlicencia;
    }

    public void setDataCaducitatLlicencia(LocalDate dataCaducitatLlicencia) {
        this.dataCaducitatLlicencia = dataCaducitatLlicencia;
    }

    public String getNumTargetaCredit() {
        return numTargetaCredit;
    }

    public void setNumTargetaCredit(String numTargetaCredit) {
        this.numTargetaCredit = numTargetaCredit;
    }

    public String getAdrecaDomicili() {
        return adrecaDomicili;
    }

    public void setAdrecaDomicili(String adrecaDomicili) {
        this.adrecaDomicili = adrecaDomicili;
    }

    public Reputacio getReputacio() {
        return reputacio;
    }

    public void setReputacio(Reputacio reputacio) {
        this.reputacio = reputacio;
    }
}
