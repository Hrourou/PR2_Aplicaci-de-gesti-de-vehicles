package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Table(name = "reserves")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate dataInici;

    @Column(nullable = false)
    private LocalDate dataFi;

    @Column(nullable = false)
    private BigDecimal preuFinal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstatReserva estat = EstatReserva.ACTIVA;

    @ManyToOne
    @JoinColumn(name = "vehicle_matricula", nullable = false)
    private Vehicle vehicle;
    private String motiuCancelacio;
    private BigDecimal percentatgeRetorn;

    //
    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private Usuaris client;

    private LocalDateTime dataHoraLliurament;

    @Column(length = 500)
    private String estatLliuramentDescripcio;

    @ElementCollection
    @CollectionTable(
            name = "reserva_fotos_lliurament",
            joinColumns = @JoinColumn(name = "reserva_id")
    )
    @Column(name = "foto_id", length = 64) // GridFS suele usar id tipo string/hex
    private java.util.List<String> fotosLliuramentIds = new java.util.ArrayList<>();

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dataHoraRetorn;

    @Column(precision = 10, scale = 2)
    private BigDecimal importRetengut;   // retenido (fiança o parte)

    @Column(precision = 10, scale = 2)
    private BigDecimal importRetornat;   // devuelto al cliente

    private Integer horesRetard;

    public Reserva() {
    }

    // GETTERS & SETTERS
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDataInici() {
        return dataInici;
    }

    public void setDataInici(LocalDate dataInici) {
        this.dataInici = dataInici;
    }

    public LocalDate getDataFi() {
        return dataFi;
    }

    public void setDataFi(LocalDate dataFi) {
        this.dataFi = dataFi;
    }

    public BigDecimal getPreuFinal() {
        return preuFinal;
    }

    public void setPreuFinal(BigDecimal preuFinal) {
        this.preuFinal = preuFinal;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public LocalDateTime getDataHoraLliurament() {
        return dataHoraLliurament;
    }

    public void setDataHoraLliurament(LocalDateTime dataHoraLliurament) {
        this.dataHoraLliurament = dataHoraLliurament;
    }

    public String getEstatLliuramentDescripcio() {
        return estatLliuramentDescripcio;
    }

    public void setEstatLliuramentDescripcio(String estatLliuramentDescripcio) {
        this.estatLliuramentDescripcio = estatLliuramentDescripcio;
    }

    public List<String> getFotosLliuramentIds() {
        return fotosLliuramentIds;
    }

    public void setFotosLliuramentIds(List<String> fotosLliuramentIds) {
        this.fotosLliuramentIds = fotosLliuramentIds;
    }

    public LocalDateTime getDataHoraRetorn() {
        return dataHoraRetorn;
    }

    public void setDataHoraRetorn(LocalDateTime dataHoraRetorn) {
        this.dataHoraRetorn = dataHoraRetorn;
    }

    public BigDecimal getImportRetengut() {
        return importRetengut;
    }

    public void setImportRetengut(BigDecimal importRetengut) {
        this.importRetengut = importRetengut;
    }

    public BigDecimal getImportRetornat() {
        return importRetornat;
    }

    public void setImportRetornat(BigDecimal importRetornat) {
        this.importRetornat = importRetornat;
    }

    public Integer getHoresRetard() {
        return horesRetard;
    }

    public void setHoresRetard(Integer horesRetard) {
        this.horesRetard = horesRetard;
    }

    public Usuaris getClient() {
        return client;
    }

    public void setClient(Usuaris client) {
        this.client = client;
    }

    public EstatReserva getEstat() {
        return estat;
    }

    public void setEstat(EstatReserva estat) {
        this.estat = estat;
    }

    public String getMotiuCancelacio() {
        return motiuCancelacio;
    }

    public void setMotiuCancelacio(String motiuCancelacio) {
        this.motiuCancelacio = motiuCancelacio;
    }

    public BigDecimal getPercentatgeRetorn() {
        return percentatgeRetorn;
    }

    public void setPercentatgeRetorn(BigDecimal percentatgeRetorn) {
        this.percentatgeRetorn = percentatgeRetorn;
    }
    

}
