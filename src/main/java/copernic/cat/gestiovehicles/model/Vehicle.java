package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @Column(length = 10, nullable = false)
    @Size(max = 10)
    @NotBlank
    private String matricula;

    private String tipus;

    @Min(value = 0, message = "La potència no pot ser negativa")
    @Max(value = 2000, message = "La potència és massa alta")
    private int potencia;

    private String color;

    @PositiveOrZero(message = "El preu per hora no pot ser negatiu")
    @Max(value = 1000, message = "El preu per hora és massa alt")
    private double preuHora;

    @PositiveOrZero(message = "El límit de km no pot ser negatiu")
    @Max(value = 1000000, message = "El límit de km és massa alt")
    private int kmLimit;

    @Min(value = 1, message = "El mínim de dies ha de ser com a mínim 1")
    @Max(value = 365, message = "Massa dies mínims")
    private int minDiesLloguer;

    @Min(value = 1, message = "El màxim de dies ha de ser com a mínim 1")
    @Max(value = 365, message = "Massa dies màxims")
    private int maxDiesLloguer;

    @PositiveOrZero(message = "La fiança no pot ser negativa")
    @Max(value = 10000, message = "La fiança és massa alta")
    private double fiansaStandard;

    // Documentos simples (si quieres seguir usando rutas)
    @ElementCollection
    @CollectionTable(name = "vehicle_documents", joinColumns = @JoinColumn(name = "vehicle_matricula"))
    @Column(name = "document_path")
    private List<String> documents = new ArrayList<>();

    @Column(columnDefinition = "TEXT")
    private String comentariPrivat;

    // Relación con Reserva
    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reserva> reserves = new ArrayList<>();

    public Vehicle() {
    }

    // Getters y setters
    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {        
        if (matricula != null) {
            this.matricula = matricula.toUpperCase();
        }
    }

    public String getTipus() {
        return tipus;
    }

    public void setTipus(String tipus) {
        this.tipus = tipus;
    }

    public int getPotencia() {
        return potencia;
    }

    public void setPotencia(int potencia) {
        this.potencia = potencia;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public double getPreuHora() {
        return preuHora;
    }

    public void setPreuHora(double preuHora) {
        this.preuHora = preuHora;
    }

    public int getKmLimit() {
        return kmLimit;
    }

    public void setKmLimit(int kmLimit) {
        this.kmLimit = kmLimit;
    }

    public int getMinDiesLloguer() {
        return minDiesLloguer;
    }

    public void setMinDiesLloguer(int minDiesLloguer) {
        this.minDiesLloguer = minDiesLloguer;
    }

    public int getMaxDiesLloguer() {
        return maxDiesLloguer;
    }

    public void setMaxDiesLloguer(int maxDiesLloguer) {
        this.maxDiesLloguer = maxDiesLloguer;
    }

    public double getFiansaStandard() {
        return fiansaStandard;
    }

    public void setFiansaStandard(double fiansaStandard) {
        this.fiansaStandard = fiansaStandard;
    }

    public List<String> getDocuments() {
        return documents;
    }

    public void setDocuments(List<String> documents) {
        this.documents = documents;
    }

    public String getComentariPrivat() {
        return comentariPrivat;
    }

    public void setComentariPrivat(String comentariPrivat) {
        this.comentariPrivat = comentariPrivat;
    }

    public List<Reserva> getReserves() {
        return reserves;
    }

    public void setReserves(List<Reserva> reserves) {
        this.reserves = reserves;
    }
}
