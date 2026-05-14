package com.example.demo;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminController {

    @Autowired
    private AdminRepository adminRepo;

    @GetMapping("/admin-login")
    public String adminLoginPage(Model model) {
        model.addAttribute("admin", new Admin());
        return "admin-login";
    }

    @PostMapping("/admin-login")
    public String adminLogin(@ModelAttribute Admin admin, HttpSession session, Model model) {

        Admin dbAdmin = adminRepo.findByEmailAndPassword(admin.getEmail(), admin.getPassword());

        if (dbAdmin != null) {
            session.setAttribute("admins", dbAdmin);
            return "redirect:/admin-dashboard";
        }

        model.addAttribute("error", "Invalid admin credentials!");
        return "admin-login";
    }

    @GetMapping("/admin/admin-logout")
    public String adminLogout(HttpSession session) {
        session.removeAttribute("admins");
        return "redirect:/admin-login";
    }

    
    @GetMapping("/admin-dashboard")
    public String adminDashboard(HttpSession session) {
        if (session.getAttribute("admins") == null) {
            return "redirect:/admin-login";
        }
        return "redirect:/admin/dashboard";

    }

    

}
