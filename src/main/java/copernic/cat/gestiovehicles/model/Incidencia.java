package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Table(name = "incidencies")
public class Incidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // <-- Atención: el join usa vehicle_matricula (tu Vehicle tiene PK String matricula)
    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicle_matricula", referencedColumnName = "matricula")
    private Vehicle vehicle;

    @ManyToOne(optional = false)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @Column(nullable = false, length = 2000)
    private String descripcio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstatIncidencia estat = EstatIncidencia.OBERTA;

    @Column(name = "cost_eur")
    private Double cost;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dataInici;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dataFi;

    @Column(name = "document_link", length = 1000)
    private String documentLink;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "incidencia", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VehicleFoto> fotos = new ArrayList<>();

    public Incidencia() {
    }

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // getters / setters (incluye getVehicle().getMatricula() en controller/servicio)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public Agent getAgent() {
        return agent;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
    }

    public String getDescripcio() {
        return descripcio;
    }

    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio;
    }

    public EstatIncidencia getEstat() {
        return estat;
    }

    public void setEstat(EstatIncidencia estat) {
        this.estat = estat;
    }

    public Double getCost() {
        return cost;
    }

    public void setCost(Double cost) {
        this.cost = cost;
    }

    public LocalDateTime getDataInici() {
        return dataInici;
    }

    public void setDataInici(LocalDateTime dataInici) {
        this.dataInici = dataInici;
    }

    public LocalDateTime getDataFi() {
        return dataFi;
    }

    public void setDataFi(LocalDateTime dataFi) {
        this.dataFi = dataFi;
    }

    public String getDocumentLink() {
        return documentLink;
    }

    public void setDocumentLink(String documentLink) {
        this.documentLink = documentLink;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<VehicleFoto> getFotos() {
        return fotos;
    }

    public void setFotos(List<VehicleFoto> fotos) {
        this.fotos = fotos;
    }

    public void addFoto(VehicleFoto foto) {
        fotos.add(foto);
        foto.setIncidencia(this);
    }

    public void removeFoto(VehicleFoto foto) {
        fotos.remove(foto);
        foto.setIncidencia(null);
    }
}
