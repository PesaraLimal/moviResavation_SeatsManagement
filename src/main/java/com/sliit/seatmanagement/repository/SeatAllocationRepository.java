package com.sliit.seatmanagement.repository;

import com.sliit.seatmanagement.entity.SeatAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import jakarta.persistence.LockModeType;

public interface SeatAllocationRepository extends JpaRepository<SeatAllocation, Integer> {
    List<SeatAllocation> findByShowtimeId(Integer showtimeId);

    @Modifying
    @Transactional
    void deleteByShowtimeId(Integer showtimeId);

    @Modifying
    @Transactional
    void deleteByShowtimeIdAndSeat_SeatId(Integer showtimeId, Integer seatId);


    @Modifying
    @Transactional
    @Query("DELETE FROM SeatAllocation sa WHERE sa.seat.hall.hallId = :hallId")
    void deleteByHallId(@Param("hallId") Integer hallId);

    List<SeatAllocation> findBySeat_Hall_HallId(Integer hallId);

    // FIXED: Added missing method
    List<SeatAllocation> findBySeat_SeatIdAndShowtimeId(Integer seatId, Integer showtimeId);

    // Lock a seat allocation row for a given seat and showtime to prevent races
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT sa FROM SeatAllocation sa WHERE sa.seat.seatId = :seatId AND sa.showtimeId = :showtimeId")
    List<SeatAllocation> lockBySeatAndShowtime(@Param("seatId") Integer seatId, @Param("showtimeId") Integer showtimeId);

    @Query("SELECT sa FROM SeatAllocation sa WHERE sa.seat.hall.hallId = :hallId AND sa.showtimeId = :showtimeId")
    List<SeatAllocation> findByHallAndShowtime(@Param("hallId") Integer hallId, @Param("showtimeId") Integer showtimeId);
}