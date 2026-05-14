package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    @Autowired
    private VehicleRepository vehicleRepo;

    @Autowired
    private LoginRepository loginRepo;

    @Autowired
    private UserBookingRepository bookingRepo;

    // 🏠 --- Dashboard Home ---
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {

        if (session.getAttribute("admins") == null) {
            return "redirect:/admin-login";
        }

        model.addAttribute("totalVehicles", vehicleRepo.count());
        model.addAttribute("totalUsers", loginRepo.count());
        model.addAttribute("totalBookings", bookingRepo.count());

        Double totalRevenue = bookingRepo.totalRevenue();
        model.addAttribute("totalRevenue", totalRevenue != null ? totalRevenue : 0);

        return "admin-dashboard"; // ✅ VIEW NAME
    }



    
    // ✅ Payment / Revenue Page
    @GetMapping("/revenue")
    public String revenueHistory(Model model) {
        // Stats (optional, you can show same as dashboard)
        model.addAttribute("totalVehicles", vehicleRepo.count());
        model.addAttribute("totalUsers", loginRepo.count());
        model.addAttribute("totalBookings", bookingRepo.count());

        Double totalRevenue = bookingRepo.totalRevenue();
        model.addAttribute("totalRevenue", totalRevenue != null ? totalRevenue : 0);

        // Optional: List of all bookings with amount
        model.addAttribute("bookings", bookingRepo.findAll());

        return "revenue-history"; // your HTML page
    }
    
 // 👥 --- Show bookings for a specific user ---
    @GetMapping("/users/{userId}/bookings")
    public String userBookings(@PathVariable Long userId, Model model) {
        // Fetch user
        Login user = loginRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Fetch only bookings for this user
        List<UserBooking> bookings = bookingRepo.findByUser_Id(userId);

        model.addAttribute("bookings", bookings);
        model.addAttribute("user", user);

        // Optional: total revenue for this user
        Double userRevenue = bookingRepo.totalRevenueByUser(userId);
        model.addAttribute("totalRevenue", userRevenue != null ? userRevenue : 0);

        return "user-bookings"; // make sure this Thymeleaf template exists
    }




    // 🚗 --- Add Vehicle ---
    @GetMapping("/add-vehicle")
    public String addVehicleForm(Model model) {
        model.addAttribute("vehicle", new Vehicle());
        return "add-vehicle";
    }

    @PostMapping("/save-vehicle")
    public String saveVehicle(@ModelAttribute Vehicle vehicle, RedirectAttributes redirectAttributes) {
        vehicleRepo.save(vehicle);
        redirectAttributes.addFlashAttribute("success", "Vehicle added successfully!");
        return "redirect:/admin/vehicles";
    }

    // 🚘 --- List Vehicles ---
    @GetMapping("/vehicles")
    public String listVehicles(Model model) {
        model.addAttribute("vehicles", vehicleRepo.findAll());
        return "vehicle-list";
    }

    // 🛠️ --- Edit Vehicle ---
    @GetMapping("/vehicle/edit/{id}")
    public String editVehicleForm(@PathVariable Long id, Model model) {
        Vehicle vehicle = vehicleRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));
        model.addAttribute("vehicle", vehicle);
        return "edit-vehicle";
    }

    @PostMapping("/vehicle/edit/{id}")
    public String updateVehicle(@PathVariable Long id,
                                @ModelAttribute Vehicle vehicle,
                                RedirectAttributes redirectAttributes) {
        Vehicle existing = vehicleRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        existing.setName(vehicle.getName());
        existing.setBrand(vehicle.getBrand());
        existing.setPricePerDay(vehicle.getPricePerDay());
        existing.setFuelType(vehicle.getFuelType());
        existing.setFuelCharge(vehicle.getFuelCharge());
        existing.setImageUrl(vehicle.getImageUrl());

        vehicleRepo.save(existing);
        redirectAttributes.addFlashAttribute("success", "Vehicle updated successfully!");
        return "redirect:/admin/vehicles";
    }

    // 🗑️ --- Delete Vehicle ---
    @PostMapping("/vehicle/delete/{id}")
    public String deleteVehicle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        vehicleRepo.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Vehicle deleted successfully!");
        return "redirect:/admin/vehicles";
    }

    // 👥 --- List Users ---
    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", loginRepo.findAll());
        return "user-list";
    }

    // 📅 --- List Bookings ---
    @GetMapping("/bookings")
    public String listBookings(Model model) {
        model.addAttribute("bookings", bookingRepo.findAll());
        return "booking-list";
    }

    // ✅ --- Confirm Booking ---
    @GetMapping("/bookings/confirm/{id}")
    public String confirmBooking(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        UserBooking booking = bookingRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        booking.setStatus("Confirmed");
        bookingRepo.save(booking);

        redirectAttributes.addFlashAttribute("success", "Booking confirmed successfully!");
        return "redirect:/admin/bookings";
    }

    // ❌ --- Cancel Booking ---
    @GetMapping("/bookings/cancel/{id}")
    public String cancelBooking(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        UserBooking booking = bookingRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        booking.setStatus("Cancelled");
        bookingRepo.save(booking);

        redirectAttributes.addFlashAttribute("success", "Booking cancelled successfully!");
        return "redirect:/admin/bookings";
    }

    // 🗑️ --- Delete Booking ---
    @GetMapping("/bookings/delete/{id}")
    public String deleteBooking(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        bookingRepo.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Booking deleted successfully!");
        return "redirect:/admin/bookings";
    }
}
