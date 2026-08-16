package org.example.demoapp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "truck")
public class TruckEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tones", nullable = false)
    private int tones;

    @Column(name = "number_plate", nullable = false, length = 20)
    private String numberPlate;

    @Column(name = "assurance", length = 100)
    private String assurance;

    protected TruckEntity() {
    }

    public TruckEntity(int tones, String numberPlate, String assurance) {
        this.tones = tones;
        this.numberPlate = numberPlate;
        this.assurance = assurance;
    }

    public Long getId() {
        return id;
    }

    public int getTones() {
        return tones;
    }

    public void setTones(int tones) {
        this.tones = tones;
    }

    public String getNumberPlate() {
        return numberPlate;
    }

    public void setNumberPlate(String numberPlate) {
        this.numberPlate = numberPlate;
    }

    public String getAssurance() {
        return assurance;
    }

    public void setAssurance(String assurance) {
        this.assurance = assurance;
    }
}
