package com.example.lab6_20210779.model;

import com.google.firebase.Timestamp;
import java.io.Serializable;

public class Vehicle implements Serializable {
    public String id;
    public String placa;
    public String marcaModelo;
    public int anio;
    public Timestamp fechaRtv;

    public Vehicle() {}
    public Vehicle(String id, String placa, String marcaModelo, int anio, Timestamp fechaRtv) {
        this.id = id; this.placa = placa; this.marcaModelo = marcaModelo; this.anio = anio; this.fechaRtv = fechaRtv;
    }
}
