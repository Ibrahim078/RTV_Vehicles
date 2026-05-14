package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository; // optional
import java.util.List;

@Repository
public interface UserBookingRepository extends JpaRepository<UserBooking, Long> {

    // ✅ Get bookings of a particular user (by userId)
    List<UserBooking> findByUser_Id(Long userId);

    // ✅ Total revenue of all users (confirmed / paid)
    @Query("""
        SELECT SUM(u.totalAmount)
        FROM UserBooking u
        WHERE u.status = 'Confirmed' OR u.status = 'Paid'
    """)
    Double totalRevenue();

    // ✅ Total revenue of a particular user
    @Query("""
        SELECT SUM(u.totalAmount)
        FROM UserBooking u
        WHERE u.user.id = :userId
        AND (u.status = 'Confirmed' OR u.status = 'Paid')
    """)
    Double totalRevenueByUser(Long userId);
}
