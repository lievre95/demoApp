package org.example.demoapp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "inbound_delivery_request")
public class InboundDeliveryRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "carrier", nullable = false, length = 100)
    private String carrier;

    @Column(name = "company_name", nullable = false, length = 200)
    private String companyName;

    @Column(name = "goods", length = 1000)
    private String goods;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Column(name = "price", nullable = false)
    private double price;

    protected InboundDeliveryRequestEntity() {
    }

    public InboundDeliveryRequestEntity(String carrier, String companyName, String goods, LocalDate deliveryDate, double price) {
        this.carrier = carrier;
        this.companyName = companyName;
        this.goods = goods;
        this.deliveryDate = deliveryDate;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public String getCarrier() {
        return carrier;
    }

    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getGoods() {
        return goods;
    }

    public void setGoods(String goods) {
        this.goods = goods;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
