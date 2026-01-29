/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.model;

/**
 *
 * @author orjon
 */
import copernic.cat.gestiovehicles.validation.Dni;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


@Entity
@Table(name = "usuaris")
@Inheritance(strategy = InheritanceType.JOINED)
public class Usuaris {

    @Id
    @Dni(message = "La lletra del DNI no és vàlida")
    @NotBlank(message = "El DNI és obligatori")
    @Column(name = "dni", length = 9, nullable = false, unique = true)
    private String dni;

    @NotBlank(message = "El nom és obligatori")
    private String nom;

    @Email(message = "El correu no és vàlid")
    @NotBlank(message = "El correu és obligatori")
    @Pattern(regexp = "^$|^.+@.+\\..+$", message = "Format d'email no vàlid")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "La contrasenya és obligatòria")
    @Size(min = 6, message = "La contrasenya ha de tenir mínim 6 caràcters")
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;

    public enum EstatValidacio {
        PENDENT, ACCEPTAT, REBUTJAT
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "estat_validacio", nullable = false)
    private EstatValidacio estatValidacio = EstatValidacio.ACCEPTAT;

    @Column(name = "enabled", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean enabled = false;

    // ===== Constructors =====
    public Usuaris() {
    }

    public Usuaris(String nom, String email, String password, Rol rol) {
        this.nom = nom;
        this.email = email;
        this.password = password;
        this.rol = rol;
    }

    // ===== Getters i Setters =====
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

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

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }


    // ===== Enum Rol =====
    public enum Rol {
        ADMIN,
        AGENT,
        CLIENT
    }

    public EstatValidacio getEstatValidacio() {
        return estatValidacio;
    }

    public void setEstatValidacio(EstatValidacio estatValidacio) {
        this.estatValidacio = estatValidacio;
    }

}
