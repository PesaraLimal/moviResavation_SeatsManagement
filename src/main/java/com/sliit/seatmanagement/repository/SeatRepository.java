package com.sliit.seatmanagement.repository;

import com.sliit.seatmanagement.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Integer> {

    // EXISTING METHODS
    List<Seat> findByHall_HallIdAndCategory(Integer hallId, String category);

    // ADD THIS MISSING METHOD
    List<Seat> findByHall_HallIdAndCategoryAndLayout(Integer hallId, String category, String layout);

    List<Seat> findByHall_HallId(Integer hallId);

    @Query("SELECT DISTINCT s.category FROM Seat s WHERE s.hall.hallId = ?1")
    List<String> findDistinctCategoriesByHall(Integer hallId);

    @Query("SELECT DISTINCT s.layout FROM Seat s WHERE s.hall.hallId = :hallId AND s.category = :category")
    List<String> findDistinctLayoutsByHallAndCategory(@Param("hallId") Integer hallId, @Param("category") String category);

    long countByHall_HallId(Integer hallId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Seat s WHERE s.hall.hallId = :hallId")
    void deleteByHallId(@Param("hallId") Integer hallId);

    // Find seats by hall and seat number (for duplicate checking)
    List<Seat> findByHall_HallIdAndSeatNumber(Integer hallId, String seatNumber);
}