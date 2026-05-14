package com.example.demo;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String brand;
    private double pricePerDay;
    private String imageUrl;
    private String description;
    private boolean isFeatured;

    // ✅ Added fuel fields
    private String fuelType;      // Petrol / Diesel / Electric
    private double fuelCharge;    // Charge per KM

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserBooking> bookings;

    // ✅ Getters and Setters
    

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public double getPricePerDay() { return pricePerDay; }
    public void setPricePerDay(double pricePerDay) { this.pricePerDay = pricePerDay; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isFeatured() { return isFeatured; }
    public void setFeatured(boolean featured) { isFeatured = featured; }

    public List<UserBooking> getBookings() { return bookings; }
    public void setBookings(List<UserBooking> bookings) { this.bookings = bookings; }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }

    public double getFuelCharge() { return fuelCharge; }
    public void setFuelCharge(double fuelCharge) { this.fuelCharge = fuelCharge; }
}
