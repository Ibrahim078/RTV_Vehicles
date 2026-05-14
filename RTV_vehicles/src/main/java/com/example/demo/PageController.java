package com.example.demo;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;

@Controller
public class PageController {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private UserBookingRepository userBookingRepository;

    @Autowired
    private LoginRepository loginRepository;

    @Autowired
    private EmailService emailService;  // ✅ Added for sending receipts

    private final VehicleService vehicleService;

    public PageController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    // ------------------ BASIC PAGES ------------------
    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        List<Vehicle> featuredVehicles = vehicleService.getFeaturedVehicles();
        model.addAttribute("featuredVehicles", featuredVehicles);
        model.addAttribute("user", session.getAttribute("user"));
        return "index";
    }

    @GetMapping("/about") public String about() { return "about"; }
    @GetMapping("/services") public String services() { return "services"; }
    @GetMapping("/blog") public String blog() { return "blog"; }
    @GetMapping("/contact") public String contact() { return "contact"; }

    @GetMapping("/pricing")
    public String pricingPage(Model model) {
        model.addAttribute("vehicles", vehicleRepository.findAll());
        return "pricing";
    }

    @GetMapping("/car")
    public String car(Model model) {
        model.addAttribute("allVehicles", vehicleService.getAllVehicles());
        return "car";
    }

    // ------------------ AUTH ------------------
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("login", new Login());
        return "login";
    }

    @PostMapping("/login")
    public String loginUser(@ModelAttribute Login login,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        Login existingUser = loginRepository.findByEmailAndPassword(login.getEmail(), login.getPassword());
        if (existingUser != null) {
            session.setAttribute("user", existingUser);
            redirectAttributes.addFlashAttribute("success", "Welcome " + existingUser.getName());
            return "redirect:/";
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid email or password");
            return "redirect:/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("success", "Logged out successfully");
        return "redirect:/";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("login", new Login());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute Login login,
                               RedirectAttributes redirectAttributes) {
        loginRepository.save(login);
        redirectAttributes.addFlashAttribute("success", "Registration successful. Please login.");
        return "redirect:/login";
    }

    // ------------------ VEHICLE BOOKING ------------------
    @GetMapping("/book/{id}")
    public String bookVehicle(@PathVariable Long id, Model model, HttpSession session) {
        Login user = (Login) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        model.addAttribute("vehicle", vehicle);
        model.addAttribute("user", user);
        return "book";
    }
    @PostMapping("/book/{vehicleId}")
    @Transactional
    public String bookVehicle(
            @PathVariable Long vehicleId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam int days,
            @RequestParam double km,
            @RequestParam String fuelType,
            @RequestParam String paymentMode,
            @RequestParam(required = false) String paymentDone,
            @RequestParam(required = false) String sendReceipt,
            HttpSession session,
            RedirectAttributes redirectAttributes,
            Model model
    )
    {
        Login user = (Login) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        // Backend Calculation
        double fuelRate = switch (fuelType) {
            case "Petrol" -> 110;
            case "Diesel" -> 95;
            case "Electric" -> 8;
            default -> 0;
        };

        LocalDate endDate = startDate.plusDays(days);
        double rent = vehicle.getPricePerDay() * days;
        double fuelCost = km * fuelRate;
        double total = rent + fuelCost;

        // Payment Status logic
        String paymentStatus;
        if (paymentMode.equalsIgnoreCase("Online")) {
            paymentStatus = "Paid via UPI";
        } else {
            paymentStatus = "Cash Payment (To be paid)";
        }

        // Save booking
        UserBooking booking = new UserBooking();
        booking.setUser(user);
        booking.setVehicle(vehicle);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setDays(days);
        booking.setKm(km);
        booking.setFuelType(fuelType);
        booking.setFuelCharge(fuelRate);
        booking.setPaymentMode(paymentMode);
        booking.setTotalAmount(total);
        booking.setBookingDate(LocalDate.now());
        booking.setStatus("Pending");
        booking.setPaymentMode(paymentStatus); // ✅ added

        userBookingRepository.save(booking);

     // Set Payment Status for email
        String emailPaymentStatus = paymentMode.equalsIgnoreCase("Cash")
                ? "Pending (To be paid in cash)"
                : "Paid via UPI";

        // Email Receipt
        if ("true".equalsIgnoreCase(sendReceipt) || paymentMode.equalsIgnoreCase("Cash")) {
            try {
                String email = user.getEmail();
                String subject = "Your CarBook Booking Receipt";
                String message =
                        "Hello " + user.getName() + ",\n\n" +
                        "Thank you for booking with CarBook!\n\n" +
                        "Vehicle: " + vehicle.getName() + "\n" +
                        "Start Date: " + startDate + "\n" +
                        "Days: " + days + "\n" +
                        "Payment Mode: " + paymentMode + "\n" +
                        "Payment Status: " + emailPaymentStatus + "\n" +
                        "Total Amount: $" + total + "\n\n" +
                        "Safe Drive!\nTeam CarBook 🚗";

                emailService.sendBookingReceipt(email, subject, message);
                System.out.println("✅ Email sent successfully to " + email);
            } catch (Exception e) {
                System.err.println("⚠️ Failed to send email: " + e.getMessage());
            }
        }


        redirectAttributes.addFlashAttribute("msg", "Booking Successful! Receipt sent to your email.");
        return "redirect:/my-bookings";
    }


    @GetMapping("/my-bookings")
    public String myBookings(HttpSession session, Model model) {
        Login user = (Login) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        // Fetch bookings by userId (more robust)
        List<UserBooking> bookings = userBookingRepository.findByUser_Id(user.getId());

        model.addAttribute("bookings", bookings);
        model.addAttribute("totalRevenue", userBookingRepository.totalRevenueByUser(user.getId()));
        model.addAttribute("user", user);

        return "my-bookings";
    }


    @GetMapping("/cancel-booking/{bookingId}")
    public String cancelBooking(@PathVariable Long bookingId,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {

        Login user = (Login) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        UserBooking booking = userBookingRepository.findById(bookingId).orElse(null);

        if (booking != null && booking.getUser().getId().equals(user.getId())) {
            booking.setStatus("Cancelled");
            userBookingRepository.save(booking);
            redirectAttributes.addFlashAttribute("success", "Booking cancelled successfully!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid booking or unauthorized access!");
        }

        return "redirect:/my-bookings";
    }

    // ------------------ VEHICLE DETAILS ------------------
    @GetMapping("/vehicle/{id}")
    public String vehicleDetails(@PathVariable Long id, Model model, HttpSession session) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        model.addAttribute("vehicle", vehicle);
        model.addAttribute("user", session.getAttribute("user"));
        return "vehicle-details";
    }
}
