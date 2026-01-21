package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @Column(length = 10, nullable = false)
    @Size(max = 10)
    @NotBlank(message = "La matrícula és obligatòria")
    private String matricula;

    @Size(max = 50, message = "Màxim 50 caràcters")
    @NotBlank(message = "El model és obligatori")
    @Column(name = "model", nullable = false)
    private String model;

    @NotNull(message = "La potència és obligatòria")
    @Min(value = 1, message = "La potència ha de ser com a mínim 1")
    @Max(value = 2000, message = "La potència és massa alta")
    private Integer potencia;

    @Size(max = 30, message = "Màxim 30 caràcters")
    @NotBlank(message = "El color és obligatori")
    private String color;

    @NotNull(message = "El preu per dia és obligatori")
    @PositiveOrZero(message = "El preu per dia no pot ser negatiu")
    @Digits(integer = 4, fraction = 2, message = "Format incorrecte (ex: 20.50)")
    @Column(name = "preu_dia", precision = 6, scale = 2, nullable = false)
    private BigDecimal preuDia;

    @NotNull(message = "El límit de km és obligatori")
    @PositiveOrZero(message = "El límit de km no pot ser negatiu")
    @Max(value = 10000, message = "El límit de km és massa alt")
    private Integer kmLimit;

    @NotNull(message = "El mínim de dies és obligatori")
    @Min(value = 1, message = "El mínim de dies ha de ser com a mínim 1")
    @Max(value = 364, message = "El mínim de dies ha de ser com a màxim 364")
    private Integer minDiesLloguer;

    @NotNull(message = "El màxim de dies és obligatori")
    @Min(value = 1, message = "El màxim de dies ha de ser com a mínim 1")
    @Max(value = 365, message = "Massa dies màxims")
    private Integer maxDiesLloguer;

    @NotNull(message = "La fiança és obligatòria")
    @PositiveOrZero(message = "La fiança no pot ser negativa")
    @Digits(integer = 5, fraction = 2, message = "Format incorrecte (ex: 200.00)")
    @Column(name = "fiansa_standard", precision = 7, scale = 2, nullable = false)
    private BigDecimal fiansaStandard;

    @ManyToOne
    @JoinColumn(name = "localitzacio_codi_postal", referencedColumnName = "codi_postal", nullable = false)
    private Localitzacio localitzacio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipusVehicle tipus;

    @ElementCollection
    @CollectionTable(
            name = "vehicle_documents",
            joinColumns = @JoinColumn(name = "vehicle_matricula")
    )
    @Column(name = "document_path")
    private List<String> documents = new ArrayList<>();

    @Column(columnDefinition = "TEXT")
    private String comentariPrivat;

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reserva> reserves = new ArrayList<>();

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VehicleFoto> fotos = new ArrayList<>();

    @Column(name = "disponible", nullable = false)
    private boolean disponible = true;

    @Column(nullable = false)
    private boolean actiu = true;

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public Vehicle() {
    }

    // Getters y setters
    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public TipusVehicle getTipus() {
        return tipus;
    }

    public void setTipus(TipusVehicle tipus) {
        this.tipus = tipus;
    }

    public Integer getPotencia() {
        return potencia;
    }

    public void setPotencia(Integer potencia) {
        this.potencia = potencia;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public BigDecimal getPreuDia() {
        return preuDia;
    }

    public void setPreuDia(BigDecimal preuDia) {
        this.preuDia = preuDia;
    }

    public Integer getKmLimit() {
        return kmLimit;
    }

    public void setKmLimit(Integer kmLimit) {
        this.kmLimit = kmLimit;
    }

    public Integer getMinDiesLloguer() {
        return minDiesLloguer;
    }

    public void setMinDiesLloguer(Integer minDiesLloguer) {
        this.minDiesLloguer = minDiesLloguer;
    }

    public Integer getMaxDiesLloguer() {
        return maxDiesLloguer;
    }

    public void setMaxDiesLloguer(Integer maxDiesLloguer) {
        this.maxDiesLloguer = maxDiesLloguer;
    }

    public BigDecimal getFiansaStandard() {
        return fiansaStandard;
    }

    public void setFiansaStandard(BigDecimal fiansaStandard) {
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

    public List<VehicleFoto> getFotos() {
        return fotos;
    }

    public void setFotos(List<VehicleFoto> fotos) {
        this.fotos = fotos;
    }

    public Localitzacio getLocalitzacio() {
        return localitzacio;
    }

    public void setLocalitzacio(Localitzacio localitzacio) {
        this.localitzacio = localitzacio;
    }

    public boolean isActiu() {
        return actiu;
    }

    public void setActiu(boolean actiu) {
        this.actiu = actiu;
    }

}
