/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package copernic.cat.gestiovehicles.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.LocalDate;

@Entity
public class Client extends Usuari {

    private String documentIdentificacio;
    private LocalDate dataCaducitatDoc;
    private String llicenciaConduir;
    private LocalDate dataCaducitatLlicencia;
    private String numTargetaCredit;
    private String adrecaDomicili;

    @Enumerated(EnumType.STRING)
    private Reputacio reputacio;

    public Client() {
        super();
    }

    public Client(String dni, String nom, String cognoms,
                  String documentIdentificacio, LocalDate dataCaducitatDoc,
                  String llicenciaConduir, LocalDate dataCaducitatLlicencia,
                  String numTargetaCredit, String adrecaDomicili,
                  Reputacio reputacio) {
        super(dni, nom, cognoms, null, null, null, null, null);
        this.documentIdentificacio = documentIdentificacio;
        this.dataCaducitatDoc = dataCaducitatDoc;
        this.llicenciaConduir = llicenciaConduir;
        this.dataCaducitatLlicencia = dataCaducitatLlicencia;
        this.numTargetaCredit = numTargetaCredit;
        this.adrecaDomicili = adrecaDomicili;
        this.reputacio = reputacio;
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