package com.example.lab6_20210779.model;

import com.google.firebase.Timestamp;
import java.io.Serializable;

public class FuelRecord implements Serializable {
    public String id5;
    public String vehicleId;
    public Timestamp fecha;
    public double litros;
    public long kmActual;
    public double precioTotal;
    public String tipo;

    public FuelRecord() {}
    public FuelRecord(String id5, String vehicleId, Timestamp fecha, double litros, long kmActual, double precioTotal, String tipo) {
        this.id5=id5; this.vehicleId=vehicleId; this.fecha=fecha; this.litros=litros; this.kmActual=kmActual; this.precioTotal=precioTotal; this.tipo=tipo;
    }
}
