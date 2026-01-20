/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 *
 * @author orjon
 */
public class ClientEditDto {

    @NotBlank(message = "El nom és obligatori")
    private String nom;

    @NotBlank(message = "Els cognoms són obligatoris")
    private String cognoms;

    @NotBlank(message = "La nacionalitat és obligatòria")
    private String nacionalitat;

    @NotBlank(message = "El telèfon és obligatori")
    @Pattern(regexp = "^[0-9]{9}$", message = "El telèfon ha de tenir 9 dígits")

    private String telefon;

    @NotBlank(message = "El tipus de llicència és obligatori")
    private String tipusLlicencia;

    @NotNull(message = "La data de caducitat del document és obligatòria")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate caducitatDocument;

    @NotNull(message = "La data de caducitat de la llicència és obligatòria")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate caducitatLlicencia;

    @NotBlank(message = "El número de targeta és obligatori")
    @Pattern(regexp = "^\\d{16}$", message = "El número de targeta ha de tenir 16 dígits")
    private String numeroTargeta;

    @NotBlank(message = "L'adreça és obligatòria")
    private String adrecaDomicili;

    private String password; // opcional: si es buida, no valida el min (Spring lo suele tratar como "")

    // Validación backend: no permitir > 2060
    @AssertTrue(message = "La data de caducitat del document no pot ser posterior a l'any 2060")
    public boolean isCaducitatDocumentOk() {
        return caducitatDocument == null || caducitatDocument.getYear() <= 2060;
    }

    @AssertTrue(message = "La data de caducitat de la llicència no pot ser posterior a l'any 2060")
    public boolean isCaducitatLlicenciaOk() {
        return caducitatLlicencia == null || caducitatLlicencia.getYear() <= 2060;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public LocalDate getCaducitatDocument() {
        return caducitatDocument;
    }

    public void setCaducitatDocument(LocalDate caducitatDocument) {
        this.caducitatDocument = caducitatDocument;
    }

    public String getTipusLlicencia() {
        return tipusLlicencia;
    }

    public void setTipusLlicencia(String tipusLlicencia) {
        this.tipusLlicencia = tipusLlicencia;
    }

    public LocalDate getCaducitatLlicencia() {
        return caducitatLlicencia;
    }

    public void setCaducitatLlicencia(LocalDate caducitatLlicencia) {
        this.caducitatLlicencia = caducitatLlicencia;
    }

    public String getNumeroTargeta() {
        return numeroTargeta;
    }

    public void setNumeroTargeta(String numeroTargeta) {
        this.numeroTargeta = numeroTargeta;
    }

    public String getAdrecaDomicili() {
        return adrecaDomicili;
    }

    public void setAdrecaDomicili(String adrecaDomicili) {
        this.adrecaDomicili = adrecaDomicili;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCognoms() {
        return cognoms;
    }

    public void setCognoms(String cognoms) {
        this.cognoms = cognoms;
    }

    public String getNacionalitat() {
        return nacionalitat;
    }

    public void setNacionalitat(String nacionalitat) {
        this.nacionalitat = nacionalitat;
    }
    

}
