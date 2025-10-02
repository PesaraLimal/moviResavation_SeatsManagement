package com.sliit.seatmanagement.repository;

import com.sliit.seatmanagement.entity.Hall;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HallRepository extends JpaRepository<Hall, Integer> {
    // No custom methods needed for now
}