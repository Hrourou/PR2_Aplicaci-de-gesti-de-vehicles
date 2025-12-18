package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "reserves")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dataInici;
    private LocalDate dataFi;
    private double preuFinal;

    // Relación con Vehicle (muchas reservas para un vehículo)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_matricula")
    private Vehicle vehicle;

    // Relación con Client (muchas reservas para un cliente)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    // Añadir para ajustar el estado de reserva
    
    // Guardamos el estado de la reserva (activa o cancelada)
    // EnumType.STRING guarda el texto ("ACTIVA" o "CANCELADA") en la BD
    @Enumerated(EnumType.STRING)

    // Y que el estado no sea null
    // Porque todas las reservas deben tener un estado
    @Column(nullable = false)
    private EstatReserva estat;
    
    
    // Constructors
    public Reserva() {}

    // Getters y setters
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

    public double getPreuFinal() {
        return preuFinal;
    }

    public void setPreuFinal(double preuFinal) {
        this.preuFinal = preuFinal;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }  
    
    // GET I SET
    public EstatReserva getEstat() {
        return estat;
    }

    
    public void setEstat(EstatReserva estat) {
        this.estat = estat;
    }


    // Enum para controlar si la reserva está activa o cancelada
    
    public enum EstatReserva {
        ACTIVA,
        CANCELADA
    }
}
