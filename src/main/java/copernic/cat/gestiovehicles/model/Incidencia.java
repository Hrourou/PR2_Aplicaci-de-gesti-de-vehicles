/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */



package copernic.cat.gestiovehicles.model;

import jakarta.persistence.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Date;
import java.util.List;



@Entity
@Table(name = "incidencies")
public class Incidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idIncidencia;

    private String vehicleId;
    private String descripcio;
    private String documentsAdjunts;
    private String responsabilitat;
    private String tipus;

    @Enumerated(EnumType.STRING)
    private Estat estat;

    private Float cost;
    private Date data;

    @Transient
    private List<MultipartFile> fotos;

  
    public Long getIdIncidencia() { return idIncidencia; }
    public void setIdIncidencia(Long idIncidencia) { this.idIncidencia = idIncidencia; }

    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }

    public String getDescripcio() { return descripcio; }
    public void setDescripcio(String descripcio) { this.descripcio = descripcio; }

    public String getDocumentsAdjunts() { return documentsAdjunts; }
    public void setDocumentsAdjunts(String documentsAdjunts) { this.documentsAdjunts = documentsAdjunts; }

    public String getResponsabilitat() { return responsabilitat; }
    public void setResponsabilitat(String responsabilitat) { this.responsabilitat = responsabilitat; }

    public String getTipus() { return tipus; }
    public void setTipus(String tipus) { this.tipus = tipus; }

    public Estat getEstat() { return estat; }
    public void setEstat(Estat estat) { this.estat = estat; }

    public Float getCost() { return cost; }
    public void setCost(Float cost) { this.cost = cost; }

    public Date getData() { return data; }
    public void setData(Date data) { this.data = data; }

    public List<MultipartFile> getFotos() { return fotos; }
    public void setFotos(List<MultipartFile> fotos) { this.fotos = fotos; }

    public enum Estat {
        EnCurs, Oberta, Tancada
    }
}
