package com.example.demo;

import jakarta.persistence.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
public class UserBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private Login user;

    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    private LocalDate bookingDate = LocalDate.now(); // ✅ default booking date

    private int days;
    private String paymentMode;
    private double totalAmount;

    private String fuelType;
    private double fuelCharge;
    private double km;

    // ✅ Default booking status
    @Column(nullable = false)
    private String status;

    // ✅ Automatically set default values before saving
    @PrePersist
    public void setDefaultStatus() {
        if (this.bookingDate == null) {
            this.bookingDate = LocalDate.now();
        }
        if (this.status == null || this.status.isEmpty()) {
            this.status = "Pending";
        }
    }

    // ✅ Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Login getUser() { return user; }
    public void setUser(Login user) { this.user = user; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }

    public int getDays() { return days; }
    public void setDays(int days) { this.days = days; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }

    public double getFuelCharge() { return fuelCharge; }
    public void setFuelCharge(double fuelCharge) { this.fuelCharge = fuelCharge; }

    public double getKm() { return km; }
    public void setKm(double km) { this.km = km; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
