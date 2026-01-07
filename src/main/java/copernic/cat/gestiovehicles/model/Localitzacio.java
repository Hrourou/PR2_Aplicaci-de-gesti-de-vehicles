package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "localitzacio")
public class Localitzacio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El codi postal és obligatori")
    @Pattern(regexp = "^[0-9]{5}$", message = "El codi postal ha de tenir exactament 5 dígits")
    @Column(nullable = false, length = 5)
    private String codiPostal;

    @NotBlank(message = "El nom és obligatori")
    @Size(max = 80, message = "Màxim 80 caràcters")
    @Column(nullable = false, length = 80)
    private String nom;

    @NotBlank(message = "L'adreça és obligatòria")
    @Size(max = 120, message = "Màxim 120 caràcters")
    @Column(nullable = false, length = 120)
    private String adreca;

    @NotBlank(message = "La ciutat és obligatòria")
    @Size(max = 80, message = "Màxim 80 caràcters")
    @Column(nullable = false, length = 80)
    private String ciutat;

    // Opcional: vacío o 9 dígitos
    @Pattern(regexp = "^$|^[0-9]{9}$", message = "El telèfon ha de tenir 9 dígits")
    @Column(length = 9)
    private String telefonContacte;

    // Opcional: vacío o email
    @Email(message = "Format d'email no vàlid")
    @Pattern(regexp = "^$|^.+@.+\\..+$", message = "Format d'email no vàlid")
    @Column(length = 120)
    private String emailContacte;

    @NotNull(message = "La capacitat de vehicles és obligatòria")
    @Min(value = 0, message = "La capacitat no pot ser negativa")
    @Column(nullable = false)
    private Integer capacitatVehicles;

    @Column(columnDefinition = "TEXT")
    private String observacions;

    @OneToMany(mappedBy = "localitzacio")
    private List<Vehicle> vehicles = new ArrayList<>();

    public Localitzacio() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getAdreca() {
        return adreca;
    }

    public void setAdreca(String adreca) {
        this.adreca = adreca;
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

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public void setVehicles(List<Vehicle> vehicles) {
        this.vehicles = vehicles;
    }
}
