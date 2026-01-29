package copernic.cat.gestiovehicles.model;

import copernic.cat.gestiovehicles.model.Reserva;
import copernic.cat.gestiovehicles.model.Usuaris;
import copernic.cat.gestiovehicles.validation.Dni;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clients")
public class Client extends Usuaris {

    @NotBlank(message = "El telèfon és obligatori")
    @Pattern(regexp = "^[0-9]{9}$", message = "El telèfon ha de tenir 9 dígits")
    @Column(nullable = false, length = 9)
    private String telefon;

    @NotBlank(message = "El número d'identificació és obligatori")
    @Size(max = 20, message = "Màxim 20 caràcters")
    @Pattern(
            regexp = "^[0-9]{8}[A-Za-z]$",
            message = "El DNI ha de tenir 8 números i una lletra (ex: 12345678Z)"
    )
    @Dni
    @Column(nullable = false, length = 9)
    private String numeroIdentificacio;

    @NotNull(message = "La data de caducitat del document és obligatòria")
    private LocalDate caducitatDocument;

    @NotBlank(message = "El tipus de llicència és obligatori")
    @Size(max = 10, message = "Màxim 10 caràcters")
    @Column(nullable = false)
    private String tipusLlicencia;

    @NotNull(message = "La data de caducitat de la llicència és obligatòria")
    private LocalDate caducitatLlicencia;

    @NotBlank(message = "El número de targeta és obligatori")
    @Pattern(regexp = "^\\d{16}$", message = "El número de targeta ha de tenir 16 dígits")
    @Column(nullable = false, length = 19)
    private String numeroTargeta;

    @NotBlank(message = "L'adreça és obligatòria")
    @Size(max = 150, message = "Màxim 150 caràcters")
    @Column(nullable = false)
    private String adrecaDomicili;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reserva> reserves = new ArrayList<>();
    @Column(length = 24) // ObjectId suele ser 24 chars
    private String dniImageId;

    @Column(length = 24)
    private String llicenciaImageId;

    @NotBlank(message = "La nacionalitat és obligatòria")
    @Size(max = 50, message = "Màxim 50 caràcters")
    @Column(nullable = false, length = 50)
    private String nacionalitat;
    @NotBlank(message = "Els cognoms són obligatoris")
    @Column(nullable = false, length = 80)
    private String cognoms;

    public Client() {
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

    public List<Reserva> getReserves() {
        return reserves;
    }

    public void setReserves(List<Reserva> reserves) {
        this.reserves = reserves;
    }

    public String getDniImageId() {
        return dniImageId;
    }

    public void setDniImageId(String dniImageId) {
        this.dniImageId = dniImageId;
    }

    public String getLlicenciaImageId() {
        return llicenciaImageId;
    }

    public void setLlicenciaImageId(String llicenciaImageId) {
        this.llicenciaImageId = llicenciaImageId;
    }

    public String getNacionalitat() {
        return nacionalitat;
    }

    public void setNacionalitat(String nacionalitat) {
        this.nacionalitat = nacionalitat;
    }

    public String getCognoms() {
        return cognoms;
    }

    public void setCognoms(String cognoms) {
        this.cognoms = cognoms;
    }
    

}
