package com.sliit.seatmanagement.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "seat_allocations",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_seat_showtime", columnNames = {"seat_id", "showtime_id"})
        }
)
public class SeatAllocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Column(name = "showtime_id")
    private Integer showtimeId;

    private String status; // booked / available / blocked

    public SeatAllocation() {}

    // Updated constructor with proper seat reference
    public SeatAllocation(Seat seat, Integer showtimeId, String status) {
        this.seat = seat;
        this.showtimeId = showtimeId;
        this.status = status;
    }

    // Getters & Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Seat getSeat() {
        return seat;
    }

    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    public Integer getShowtimeId() {
        return showtimeId;
    }

    public void setShowtimeId(Integer showtimeId) {
        this.showtimeId = showtimeId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}