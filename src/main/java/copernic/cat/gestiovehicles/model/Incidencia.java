/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package copernic.cat.gestiovehicles.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;

@Document(collection = "incidencies") 
public class Incidencia {

    @Id
    private String idIncidencia; 
    private String descripcio;
    private LocalDate data;
    private Float cost;
    private EstatIncidencia estat;
    private String documentsAdjunts;

    public Incidencia() {}

    public Incidencia(String idIncidencia, String descripcio, LocalDate data, Float cost,
                      EstatIncidencia estat, String documentsAdjunts) {
        this.idIncidencia = idIncidencia;
        this.descripcio = descripcio;
        this.data = data;
        this.cost = cost;
        this.estat = estat;
        this.documentsAdjunts = documentsAdjunts;
    }

    public String getIdIncidencia() {
        return idIncidencia;
    }

    public void setIdIncidencia(String idIncidencia) {
        this.idIncidencia = idIncidencia;
    }

    public String getDescripcio() {
        return descripcio;
    }

    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public Float getCost() {
        return cost;
    }

    public void setCost(Float cost) {
        this.cost = cost;
    }

    public EstatIncidencia getEstat() {
        return estat;
    }

    public void setEstat(EstatIncidencia estat) {
        this.estat = estat;
    }

    public String getDocumentsAdjunts() {
        return documentsAdjunts;
    }

    public void setDocumentsAdjunts(String documentsAdjunts) {
        this.documentsAdjunts = documentsAdjunts;
    }

    @Override
    public String toString() {
        return "Incidencia{" +
                "idIncidencia='" + idIncidencia + '\'' +
                ", descripcio='" + descripcio + '\'' +
                ", data=" + data +
                ", cost=" + cost +
                ", estat=" + estat +
                ", documentsAdjunts='" + documentsAdjunts + '\'' +
                '}';
    }
}