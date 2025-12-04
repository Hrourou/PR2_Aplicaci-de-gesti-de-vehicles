package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @Column(length = 10, nullable = false)
    private String matricula; // PK

    // Datos comerciales
    private String tipus; // coche, moto, bici...
    private String motor; // eléctrico, híbrido...
    private int potencia;
    private String color;
    private double preuHora;
    private int kmLimit;
    private int minDiesLloguer;
    private int maxDiesLloguer;
    private double fiançaStandard;

    // Datos privados
    @ElementCollection
    @CollectionTable(name = "vehicle_fotos", joinColumns = @JoinColumn(name = "vehicle_matricula"))
    @Column(name = "foto_path")
    private List<String> fotos = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "vehicle_documents", joinColumns = @JoinColumn(name = "vehicle_matricula"))
    @Column(name = "document_path")
    private List<String> documents = new ArrayList<>();

    @Column(columnDefinition = "TEXT")
    private String comentariPrivat;

    // Relación con Reserva
    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reserva> reserves = new ArrayList<>();

    // Constructors
    public Vehicle() {}

    // Getters y setters
    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getTipus() {
        return tipus;
    }

    public void setTipus(String tipus) {
        this.tipus = tipus;
    }

    public String getMotor() {
        return motor;
    }

    public void setMotor(String motor) {
        this.motor = motor;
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

    public double getFiançaStandard() {
        return fiançaStandard;
    }

    public void setFiançaStandard(double fiançaStandard) {
        this.fiançaStandard = fiançaStandard;
    }

    public List<String> getFotos() {
        return fotos;
    }

    public void setFotos(List<String> fotos) {
        this.fotos = fotos;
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
