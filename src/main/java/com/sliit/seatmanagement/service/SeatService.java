package com.sliit.seatmanagement.service;

import com.sliit.seatmanagement.entity.Hall;
import com.sliit.seatmanagement.entity.Seat;
import com.sliit.seatmanagement.entity.SeatAllocation;
import com.sliit.seatmanagement.repository.HallRepository;
import com.sliit.seatmanagement.repository.SeatAllocationRepository;
import com.sliit.seatmanagement.repository.SeatRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SeatService {

    @Autowired
    private HallRepository hallRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private SeatAllocationRepository seatAllocationRepository;

    @PostConstruct
    public void initializeHalls() {
        try {
            if (hallRepository.count() == 0) {
                System.out.println("Creating initial hall (single balcony hall, 200 seats)...");
                // Create a single hall that includes a balcony layout and 200 capacity
                hallRepository.save(new Hall("Main Hall", 200, "balcony"));
            }

            // Ensure exactly one hall configured as required and seats match capacity
            List<Hall> halls = hallRepository.findAll();
            Hall hall = halls.get(0);

            boolean mutated = false;
            if (!"Main Hall".equals(hall.getName())) { hall.setName("Main Hall"); mutated = true; }
            if (hall.getCapacity() != 200) { hall.setCapacity(200); mutated = true; }
            if (!"balcony".equalsIgnoreCase(hall.getType())) { hall.setType("balcony"); mutated = true; }
            if (mutated) {
                hallRepository.save(hall);
            }

            long existingSeatCount = seatRepository.countByHall_HallId(hall.getHallId());
            if (existingSeatCount == 0 || existingSeatCount != hall.getCapacity()) {
                System.out.println("Initializing or regenerating seats for hall: " + hall.getName());
                seatAllocationRepository.deleteByHallId(hall.getHallId());
                seatRepository.deleteByHallId(hall.getHallId());
                initializeSeats(hall);
            }
        } catch (Exception e) {
            System.err.println("Error during initialization: " + e.getMessage());
        }
    }

    public void initializeSeats(Hall hall) {
        List<Seat> seats = new ArrayList<>();

        int totalSeats = hall.getCapacity();
        // Allocate 40 seats to box, remaining to standard
        int boxSeats = 40;
        int standardSeats = totalSeats - boxSeats;

        System.out.println("Initializing seats for hall: " + hall.getName() +
                ", Type: " + hall.getType() +
                ", Box seats: " + boxSeats +
                ", Standard seats: " + standardSeats);

        // bx- Create box seats with category = "box"
        for (int i = 1; i <= boxSeats; i++) {
            String seatNumber = "BX" + i;
            String type = (i % 2 == 0) ? "Couple" : "Normal";
            String status = "available";
            BigDecimal price = BigDecimal.valueOf(25.0);

            Seat boxSeat = new Seat(hall, seatNumber, type, "box", "box", status, 0, i, price);
            seats.add(boxSeat);
            System.out.println("Created box seat: " + seatNumber + " - Category: box");
        }

        // STnd - Create standard seats with category = "standard"
        String[] layouts;
        if ("balcony".equalsIgnoreCase(hall.getType())) {
            layouts = new String[]{"front", "middle", "back", "balcony"};
        } else {
            layouts = new String[]{"front", "middle", "back"};
        }

        int layoutSeats = standardSeats / layouts.length;
        int seatCounter = 1;
        int rowCounter = 1;

        for (String layout : layouts) {
            BigDecimal price = calculatePrice(layout, hall.getType());

            for (int i = 1; i <= layoutSeats; i++) {
                String seatNumber = layout.substring(0, 1).toUpperCase() + seatCounter;
                String type = (i % 10 == 0) ? "Couple" : "Normal";
                String status = "available";

                Seat standardSeat = new Seat(hall, seatNumber, type, "standard", layout, status, rowCounter, i, price);
                seats.add(standardSeat);
                System.out.println("Created standard seat: " + seatNumber + " - Category: standard, Layout: " + layout);
                seatCounter++;
            }
            rowCounter++;
        }

        List<Seat> savedSeats = seatRepository.saveAll(seats);
        System.out.println("Total seats created for hall " + hall.getName() + ": " + savedSeats.size());

        // Print first few seat IDs for debugging
        if (!savedSeats.isEmpty()) {
            System.out.println("Sample seat IDs created:");
            for (int i = 0; i < Math.min(5, savedSeats.size()); i++) {
                System.out.println("Seat ID: " + savedSeats.get(i).getSeatId() +
                        ", Number: " + savedSeats.get(i).getSeatNumber());
            }
        }
    }

    // Add this method to reset all seats
    public void resetAllSeats() {
        try {
            System.out.println("Resetting all seats...");
            // Delete all existing seats and allocations
            seatAllocationRepository.deleteAll();
            seatRepository.deleteAll();

            // Reinitialize all halls
            List<Hall> halls = hallRepository.findAll();
            for (Hall hall : halls) {
                initializeSeats(hall);
            }
            System.out.println("All seats reset successfully!");
        } catch (Exception e) {
            System.err.println("Error resetting seats: " + e.getMessage());
            throw e;
        }
    }

    // FIXED: Better seat allocation method with proper error handling
    @org.springframework.transaction.annotation.Transactional
    public void allocateSeatForShowtime(Integer seatId, Integer showtimeId, String status) {
        try {
            System.out.println("Attempting to allocate seat ID: " + seatId + " for showtime: " + showtimeId);

            Seat seat = getSeatById(seatId);
            System.out.println("Found seat: " + seat.getSeatNumber() + " (ID: " + seat.getSeatId() + ")");

            // Lock any existing allocation rows for this seat & showtime to avoid races
            List<SeatAllocation> existing = seatAllocationRepository.lockBySeatAndShowtime(seatId, showtimeId);

            if (existing.isEmpty()) {
                System.out.println("Creating new allocation...");
                SeatAllocation allocation = new SeatAllocation(seat, showtimeId, status);
                SeatAllocation savedAllocation = seatAllocationRepository.saveAndFlush(allocation);
                System.out.println("Allocation created with ID: " + savedAllocation.getId());
            } else {
                System.out.println("Updating existing allocation...");
                SeatAllocation allocation = existing.get(0);
                allocation.setStatus(status);
                seatAllocationRepository.saveAndFlush(allocation);
            }

            // Also update seat status
            updateSeatStatus(seatId, status);
            System.out.println("Seat allocation completed successfully!");

        } catch (Exception e) {
            System.err.println("Error in allocateSeatForShowtime: " + e.getMessage());
            throw new RuntimeException("Failed to allocate seat: " + e.getMessage(), e);
        }
    }

    // FIXED: Better cancellation method
    public void cancelSeatAllocation(Integer seatId, Integer showtimeId) {
        try {
            System.out.println("Cancelling allocation for seat ID: " + seatId + ", showtime: " + showtimeId);

            List<SeatAllocation> allocations = seatAllocationRepository.findBySeat_SeatIdAndShowtimeId(seatId, showtimeId);

            if (!allocations.isEmpty()) {
                allocations.forEach(allocation -> {
                    allocation.setStatus("available");
                    seatAllocationRepository.save(allocation);
                    System.out.println("Allocation cancelled for seat ID: " + seatId);
                });
            } else {
                System.out.println("No allocation found to cancel for seat ID: " + seatId);
            }

            // Update seat status back to available
            updateSeatStatus(seatId, "available");

        } catch (Exception e) {
            System.err.println("Error in cancelSeatAllocation: " + e.getMessage());
            throw new RuntimeException("Failed to cancel seat allocation: " + e.getMessage(), e);
        }
    }

    public BigDecimal calculatePrice(String layout, String hallType) {
        if ("balcony".equalsIgnoreCase(hallType)) {
            switch (layout) {
                case "front": return BigDecimal.valueOf(18.0);
                case "middle": return BigDecimal.valueOf(15.0);
                case "back": return BigDecimal.valueOf(12.0);
                case "balcony": return BigDecimal.valueOf(22.0);
                case "box": return BigDecimal.valueOf(25.0);
                default: return BigDecimal.valueOf(15.0);
            }
        } else {
            switch (layout) {
                case "front": return BigDecimal.valueOf(15.0);
                case "middle": return BigDecimal.valueOf(12.0);
                case "back": return BigDecimal.valueOf(10.0);
                case "box": return BigDecimal.valueOf(20.0);
                default: return BigDecimal.valueOf(12.0);
            }
        }
    }



    public Hall getDefaultHallForShowtime(Integer showtimeId) {
        // Always use the single hall for all showtimes
        return hallRepository.findAll().get(0);
    }

    public List<Seat> getAvailableSeatsForShowtime(Integer showtimeId, Integer hallId, String category, String layout) {
        List<Seat> allSeats = getSeatsByHallAndAreaAndLayout(hallId, category, layout);
        return allSeats.stream()
                .filter(seat -> isSeatAvailableForShowtime(seat.getSeatId(), showtimeId))
                .collect(Collectors.toList());
    }

    public List<Seat> getAvailableSeatsForShowtime(Integer showtimeId) {
        Hall hall = getDefaultHallForShowtime(showtimeId);
        List<Seat> allSeats = seatRepository.findByHall_HallId(hall.getHallId());
        return allSeats.stream()
                .filter(seat -> isSeatAvailableForShowtime(seat.getSeatId(), showtimeId))
                .collect(Collectors.toList());
    }

    public List<Seat> getBookedSeatsForShowtime(Integer showtimeId) {
        List<SeatAllocation> allocations = seatAllocationRepository.findByShowtimeId(showtimeId);
        return allocations.stream()
                .filter(allocation -> "booked".equalsIgnoreCase(allocation.getStatus()))
                .map(SeatAllocation::getSeat)
                .collect(Collectors.toList());
    }

    private boolean isSeatAvailableForShowtime(Integer seatId, Integer showtimeId) {
        List<SeatAllocation> allocations = seatAllocationRepository.findBySeat_SeatIdAndShowtimeId(seatId, showtimeId);
        return allocations.isEmpty() || allocations.stream()
                .noneMatch(allocation -> "booked".equalsIgnoreCase(allocation.getStatus()));
    }

    public boolean isSeatBookedForShowtime(Integer seatId, Integer showtimeId) {
        List<SeatAllocation> allocations = seatAllocationRepository.findBySeat_SeatIdAndShowtimeId(seatId, showtimeId);
        return allocations.stream()
                .anyMatch(allocation -> "booked".equalsIgnoreCase(allocation.getStatus()));
    }

    public int getAvailableSeatCountForShowtime(Integer showtimeId) {
        Hall hall = getDefaultHallForShowtime(showtimeId);
        List<Seat> allSeats = seatRepository.findByHall_HallId(hall.getHallId());
        return (int) allSeats.stream()
                .filter(seat -> isSeatAvailableForShowtime(seat.getSeatId(), showtimeId))
                .count();
    }

    public int getBookedSeatCountForShowtime(Integer showtimeId) {
        return getBookedSeatsForShowtime(showtimeId).size();
    }

    public void swapSeatAllocation(Integer oldSeatId, Integer newSeatId, Integer showtimeId) {
        cancelSeatAllocation(oldSeatId, showtimeId);
        allocateSeatForShowtime(newSeatId, showtimeId, "booked");
    }

    public void resetAllocationsForShowtime(Integer showtimeId) {
        List<SeatAllocation> allocations = seatAllocationRepository.findByShowtimeId(showtimeId);

        allocations.forEach(allocation -> {
            allocation.setStatus("available");
            seatAllocationRepository.save(allocation);
        });

        Hall hall = getDefaultHallForShowtime(showtimeId);
        List<Seat> seats = seatRepository.findByHall_HallId(hall.getHallId());
        seats.forEach(seat -> {
            if (!"blocked".equalsIgnoreCase(seat.getStatus())) {
                seat.setStatus("available");
                seatRepository.save(seat);
            }
        });
    }



    public List<Seat> getSeatsByHallAndAreaAndLayout(Integer hallId, String area, String layout) {
        return seatRepository.findByHall_HallIdAndCategoryAndLayout(hallId, area, layout);
    }

    public List<String> getLayoutsByHallAndCategory(Integer hallId, String category) {
        return seatRepository.findDistinctLayoutsByHallAndCategory(hallId, category);
    }

    public List<Seat> getSeatsByHall(Integer hallId) {
        return seatRepository.findByHall_HallId(hallId);
    }

    public Hall createHall(Hall hall) {
        Hall savedHall = hallRepository.save(hall);
        initializeSeats(savedHall);
        return savedHall;
    }

    public void deleteHall(Integer hallId) {
        seatAllocationRepository.deleteByHallId(hallId);
        seatRepository.deleteByHallId(hallId);
        hallRepository.deleteById(hallId);
    }

    public void resetHallLayout(Integer hallId) {
        Hall hall = getHallById(hallId);
        seatAllocationRepository.deleteByHallId(hallId);
        seatRepository.deleteByHallId(hallId);
        initializeSeats(hall);
    }

    

    public Seat updateSeatStatus(Integer seatId, String status) {
        Seat seat = getSeatById(seatId);
        seat.setStatus(status);
        return seatRepository.save(seat);
    }

    public Seat blockSeat(Integer seatId) {
        return updateSeatStatus(seatId, "blocked");
    }

    public Seat unblockSeat(Integer seatId) {
        return updateSeatStatus(seatId, "available");
    }

    public Seat updateSeatDetails(Integer seatId,
                                  java.math.BigDecimal price,
                                  String category,
                                  String layout,
                                  String type,
                                  String status) {
        Seat seat = getSeatById(seatId);
        if (price != null) {
            seat.setPrice(price);
        }
        if (category != null && !category.isBlank()) {
            seat.setCategory(category);
        }
        if (layout != null && !layout.isBlank()) {
            seat.setLayout(layout);
        }
        if (type != null && !type.isBlank()) {
            seat.setType(type);
        }
        if (status != null && !status.isBlank()) {
            seat.setStatus(status);
        }
        return seatRepository.save(seat);
    }

    public void bulkUpdateSeatStatus(Integer hallId, java.util.List<Integer> seatIds, String status) {
        if (seatIds == null || seatIds.isEmpty()) {
            return;
        }
        java.util.List<Seat> seats = seatRepository.findAllById(seatIds);
        for (Seat seat : seats) {
            if (seat.getHall() != null && seat.getHall().getHallId().equals(hallId)) {
                seat.setStatus(status);
            }
        }
        seatRepository.saveAll(seats);
    }

    // Delete a specific seat and its allocations
    public void deleteSeat(Integer seatId) {
        // Remove any allocations tied to this seat across all showtimes
        java.util.List<SeatAllocation> allocations = seatAllocationRepository.findAll().stream()
                .filter(a -> a.getSeat() != null && a.getSeat().getSeatId().equals(seatId))
                .collect(java.util.stream.Collectors.toList());
        if (!allocations.isEmpty()) {
            seatAllocationRepository.deleteAll(allocations);
        }
        seatRepository.deleteById(seatId);
    }

    // Bulk update price for seats by category and optional layout within a hall
    public int bulkUpdatePrices(Integer hallId, String category, String layout, java.math.BigDecimal newPrice) {
        if (hallId == null || newPrice == null || category == null || category.isBlank()) {
            return 0;
        }
        java.util.List<Seat> seats;
        if (layout != null && !layout.isBlank()) {
            seats = seatRepository.findByHall_HallIdAndCategoryAndLayout(hallId, category, layout);
        } else {
            seats = seatRepository.findByHall_HallIdAndCategory(hallId, category);
        }
        for (Seat seat : seats) {
            seat.setPrice(newPrice);
        }
        seatRepository.saveAll(seats);
        return seats.size();
    }

    public List<Hall> getAllHalls() {
        return hallRepository.findAll();
    }

    public Hall getHallById(Integer hallId) {
        return hallRepository.findById(hallId).orElseThrow(() -> new RuntimeException("Hall not found with ID: " + hallId));
    }

    public List<String> getAreasByHall(Integer hallId) {
        return seatRepository.findDistinctCategoriesByHall(hallId);
    }

    public List<Seat> getSeatsByHallAndCategory(Integer hallId, String category) {
        return seatRepository.findByHall_HallIdAndCategory(hallId, category);
    }

// Better error handling for seat lookup
    public Seat getSeatById(Integer seatId) {
        return seatRepository.findById(seatId)
                .orElseThrow(() -> new RuntimeException("Seat not found with ID: " + seatId + ". Available seat IDs: " + getAvailableSeatIds()));
    }

    // Helper method to get available seat IDs for debugging
    private List<Integer> getAvailableSeatIds() {
        return seatRepository.findAll().stream()
                .map(Seat::getSeatId)
                .collect(Collectors.toList());
    }

    public List<SeatAllocation> getSeatAllocationsByHall(Integer hallId) {
        return seatAllocationRepository.findBySeat_Hall_HallId(hallId);
    }

    public SeatAllocation createSeatAllocation(SeatAllocation allocation) {
        List<SeatAllocation> existing = seatAllocationRepository.findByShowtimeId(allocation.getShowtimeId());
        boolean conflict = existing.stream()
                .anyMatch(a -> a.getSeat().getSeatId().equals(allocation.getSeat().getSeatId())
                        && "booked".equals(a.getStatus()));

        if (conflict) {
            throw new RuntimeException("Seat already booked for this showtime");
        }

        return seatAllocationRepository.save(allocation);
    }

    public List<SeatAllocation> getSeatAllocationsByShowtime(Integer showtimeId) {
        return seatAllocationRepository.findByShowtimeId(showtimeId);
    }

    public void deleteSeatAllocation(Integer allocationId) {
        seatAllocationRepository.deleteById(allocationId);
    }

    // creeeate new seeet
    public Seat createSeat(Integer hallId, String seatNumber, String type, String category, 
                          String layout, BigDecimal price, String status, int rowNum, int colNum) {
        Hall hall = getHallById(hallId);
        
        // Check if seat number already  exists in    this hall
        List<Seat> existingSeats = seatRepository.findByHall_HallIdAndSeatNumber(hallId, seatNumber);
        if (!existingSeats.isEmpty()) {
            throw new RuntimeException("Seat number '" + seatNumber + "' already exists in this hall");
        }
        
        Seat newSeat = new Seat(hall, seatNumber, type, category, layout, status, rowNum, colNum, price);
        Seat savedSeat = seatRepository.save(newSeat);
        
        System.out.println("Created new seat: " + seatNumber + " (ID: " + savedSeat.getSeatId() + 
                          ") in hall: " + hall.getName());
        
        return savedSeat;
    }

    // Bulk delete seats
    public void bulkDeleteSeats(List<Integer> seatIds) {
        if (seatIds == null || seatIds.isEmpty()) {
            return;
        }
        
        // First, delete all allocations for these seats
        for (Integer seatId : seatIds) {
            List<SeatAllocation> allocations = seatAllocationRepository.findAll().stream()
                    .filter(a -> a.getSeat() != null && a.getSeat().getSeatId().equals(seatId))
                    .collect(Collectors.toList());
            if (!allocations.isEmpty()) {
                seatAllocationRepository.deleteAll(allocations);
            }
        }
        
        //     Then delete the seats
        seatRepository.deleteAllById(seatIds);
        System.out.println("Bulk deleted " + seatIds.size() + " seats");
    }
}