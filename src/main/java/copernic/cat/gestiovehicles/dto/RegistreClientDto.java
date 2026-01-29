/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.dto;

import copernic.cat.gestiovehicles.validation.Dni;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author orjon
 */
public class RegistreClientDto {

    @NotBlank(message = "El nom és obligatori")
    private String nom;

    @NotBlank(message = "Els cognoms són obligatoris")
    private String cognoms;

    @NotBlank(message = "La nacionalitat és obligatòria")
    private String nacionalitat;

    @Email(message = "El correu no és vàlid. Ha de ser en format correo(exemple@gmail.com)")
    @NotBlank(message = "El correu és obligatori")
    private String email;

    @NotBlank(message = "La contrasenya és obligatòria")
    @Size(min = 8, message = "La contrasenya ha de tenir mínim 8 caràcters")
    private String password;

    @NotBlank(message = "El telèfon és obligatori")
    @Pattern(regexp = "^[0-9]{9}$", message = "El telèfon ha de tenir 9 dígits")
    private String telefon;

    @NotBlank(message = "El número d'identificació és obligatori")
    @Pattern(regexp = "^[0-9]{8}[A-Za-z]$", message = "El DNI ha de tenir 8 números i una lletra (ex: 12345678Z)")
    @Dni(message = "La lletra del DNI és incorrecte")
    private String numeroIdentificacio;

    @NotNull(message = "La caducitat del document és obligatòria")
    private LocalDate caducitatDocument;

    @NotBlank(message = "El tipus de llicència és obligatori")
    private String tipusLlicencia;

    @NotNull(message = "La caducitat de la llicència és obligatòria")
    private LocalDate caducitatLlicencia;

    @NotBlank(message = "El número de targeta és obligatori")
    @Pattern(regexp = "^[0-9]{16}$", message = "La targeta ha de tenir exactament 16 dígits")
    private String numeroTargeta;

    @NotBlank(message = "L'adreça és obligatòria")
    private String adrecaDomicili;
    @NotNull(message = "La imatge del document és obligatòria")
    private MultipartFile documentImage;

    @NotNull(message = "La imatge de la llicència és obligatòria")
    private MultipartFile licenseImage;

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getNumeroIdentificacio() {
        return numeroIdentificacio;
    }

    public void setNumeroIdentificacio(String numeroIdentificacio) {
        this.numeroIdentificacio = numeroIdentificacio;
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

    public MultipartFile getDocumentImage() {
        return documentImage;
    }

    public void setDocumentImage(MultipartFile documentImage) {
        this.documentImage = documentImage;
    }

    public MultipartFile getLicenseImage() {
        return licenseImage;
    }

    public void setLicenseImage(MultipartFile licenseImage) {
        this.licenseImage = licenseImage;
    }
    

}
