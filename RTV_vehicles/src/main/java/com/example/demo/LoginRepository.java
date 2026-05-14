package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LoginRepository extends JpaRepository<Login, Long> {

    // Custom method to find user by email and password
    Login findByEmailAndPassword(String email, String password);
}
