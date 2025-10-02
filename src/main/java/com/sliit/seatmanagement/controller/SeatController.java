package com.sliit.seatmanagement.controller;

import com.sliit.seatmanagement.entity.Hall;
import com.sliit.seatmanagement.entity.Seat;
import com.sliit.seatmanagement.entity.SeatAllocation;
import com.sliit.seatmanagement.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/seats")
public class SeatController {

    @Autowired
    private SeatService seatService;

    // Landing page
    @GetMapping("/land")
    public String landingPage() {
        return "user/landing";
    }

    // 1. Show category selection
    @GetMapping("/showtime/{showtimeId}/category-selection")
    public String showCategories(@PathVariable Integer showtimeId, Model model) {
        Hall hall = seatService.getDefaultHallForShowtime(showtimeId);
        List<String> categories = seatService.getAreasByHall(hall.getHallId());
        System.out.println(hall.getHallId());
        model.addAttribute("showtimeId", showtimeId);
        model.addAttribute("hall", hall);
        model.addAttribute("categories", categories);
        return "user/categorySelection";
    }

    //  Show layouts/zones
    @GetMapping("/showtime/{showtimeId}/category/{category}/layout-selection")
    public String showLayouts(@PathVariable Integer showtimeId,
                              @PathVariable String category,
                              Model model) {
        Hall hall = seatService.getDefaultHallForShowtime(showtimeId);
        List<String> layouts = seatService.getLayoutsByHallAndCategory(hall.getHallId(), category);

        model.addAttribute("showtimeId", showtimeId);
        model.addAttribute("hall", hall);
        model.addAttribute("category", category);
        model.addAttribute("layouts", layouts);
        return "user/layoutSelection";
    }

    //  Show available seats
    @GetMapping("/showtime/{showtimeId}/category/{category}/layout/{layout}/seats")
    public String showSeats(@PathVariable Integer showtimeId,
                            @PathVariable String category,
                            @PathVariable String layout,
                            Model model) {
        Hall hall = seatService.getDefaultHallForShowtime(showtimeId);

        List<Seat> allSeats = seatService.getSeatsByHallAndAreaAndLayout(hall.getHallId(), category, layout);

        List<Seat> userBookedSeats = seatService.getBookedSeatsForShowtime(showtimeId);

        allSeats.forEach(seat -> {
            boolean isBooked = userBookedSeats.stream()
                    .anyMatch(bookedSeat -> bookedSeat.getSeatId().equals(seat.getSeatId()));
            if (isBooked) {
                seat.setStatus("booked");
            }
        });

        model.addAttribute("showtimeId", showtimeId);
        model.addAttribute("hall", hall);
        model.addAttribute("category", category);
        model.addAttribute("layout", layout);
        model.addAttribute("seats", allSeats);
        model.addAttribute("selectedSeats", userBookedSeats);
        return "user/seatAvailability";
    }

    //  Select a seat for showtime
    @PostMapping("/showtime/{showtimeId}/seat/{seatId}/select")
    public String selectSeat(@PathVariable Integer showtimeId,
                             @PathVariable Integer seatId,
                             @RequestParam String category,
                             @RequestParam String layout,
                             RedirectAttributes redirectAttributes) {
        try {
            if (seatService.isSeatBookedForShowtime(seatId, showtimeId)) {
                redirectAttributes.addFlashAttribute("error", "Seat is already booked!");
                return "redirect:/seats/showtime/" + showtimeId +
                        "/category/" + category + "/layout/" + layout + "/seats";
            }

            seatService.allocateSeatForShowtime(seatId, showtimeId, "booked");
            redirectAttributes.addFlashAttribute("success", "Seat selected successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to select seat: " + e.getMessage());
        }
        return "redirect:/seats/showtime/" + showtimeId +
                "/category/" + category + "/layout/" + layout + "/seats";
    }

    // . Cancel a seat allocation
    @PostMapping("/showtime/{showtimeId}/seat/{seatId}/cancel")
    public String cancelSeat(@PathVariable Integer showtimeId,
                             @PathVariable Integer seatId,
                             @RequestParam String category,
                             @RequestParam String layout,
                             RedirectAttributes redirectAttributes) {
        try {
            seatService.cancelSeatAllocation(seatId, showtimeId);
            redirectAttributes.addFlashAttribute("success", "Seat cancelled successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to cancel seat: " + e.getMessage());
        }
        return "redirect:/seats/showtime/" + showtimeId +
                "/category/" + category + "/layout/" + layout + "/seats";
    }

    //  Select multiple seats at once
    @PostMapping("/showtime/{showtimeId}/seats/select-multiple")
    public String selectMultipleSeats(@PathVariable Integer showtimeId,
                                      @RequestParam List<Integer> selectedSeats,
                                      @RequestParam String category,
                                      @RequestParam String layout,
                                      RedirectAttributes redirectAttributes) {
        try {
            int successCount = 0;
            int failCount = 0;

            for (Integer seatId : selectedSeats) {
                try {
                    if (!seatService.isSeatBookedForShowtime(seatId, showtimeId)) {
                        seatService.allocateSeatForShowtime(seatId, showtimeId, "booked");
                        successCount++;
                    } else {
                        failCount++;
                    }
                } catch (Exception e) {
                    failCount++;
                }
            }

            if (successCount > 0) {
                redirectAttributes.addFlashAttribute("success",
                        successCount + " seats selected successfully!" +
                                (failCount > 0 ? " " + failCount + " seats were already booked." : ""));
            } else {
                redirectAttributes.addFlashAttribute("error", "No seats were selected. They may already be booked.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to select seats: " + e.getMessage());
        }
        return "redirect:/seats/showtime/" + showtimeId +
                "/category/" + category + "/layout/" + layout + "/seats";
    }

    //  View booking summary
    @GetMapping("/showtime/{showtimeId}/summary")
    public String showSummary(@PathVariable Integer showtimeId, Model model) {
        Hall hall = seatService.getDefaultHallForShowtime(showtimeId);
        List<Seat> bookedSeats = seatService.getBookedSeatsForShowtime(showtimeId);

        BigDecimal totalPrice = bookedSeats.stream()
                .map(Seat::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("showtimeId", showtimeId);
        model.addAttribute("hall", hall);
        model.addAttribute("selectedSeats", bookedSeats);
        model.addAttribute("totalPrice", totalPrice);
        return "user/seatSummary";
    }

    // Manage user's booked seats
    @GetMapping("/showtime/{showtimeId}/my-seats")
    public String showUserSeats(@PathVariable Integer showtimeId, Model model) {
        Hall hall = seatService.getDefaultHallForShowtime(showtimeId);
        List<Seat> bookedSeats = seatService.getBookedSeatsForShowtime(showtimeId);
        List<Seat> availableSeats = seatService.getAvailableSeatsForShowtime(showtimeId);

        model.addAttribute("showtimeId", showtimeId);
        model.addAttribute("hall", hall);
        model.addAttribute("bookedSeats", bookedSeats);
        model.addAttribute("availableSeats", availableSeats);
        return "user/mySeatSelection";
    }

    // 9. Cancel user booked seat
    @PostMapping("/showtime/{showtimeId}/seat/{seatId}/cancel-user")
    public String cancelUserSeat(@PathVariable Integer showtimeId,
                                 @PathVariable Integer seatId,
                                 RedirectAttributes redirectAttributes) {
        try {
            seatService.cancelSeatAllocation(seatId, showtimeId);
            redirectAttributes.addFlashAttribute("success", "Seat cancelled successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to cancel seat: " + e.getMessage());
        }
        return "redirect:/seats/showtime/" + showtimeId + "/my-seats";
    }

    //  Edit booked seat
    @PostMapping("/showtime/{showtimeId}/seat/{seatId}/edit")
    public String editSeat(@PathVariable Integer showtimeId,
                           @PathVariable Integer seatId,
                           @RequestParam Integer newSeatId,
                           RedirectAttributes redirectAttributes) {
        try {
            if (seatService.isSeatBookedForShowtime(newSeatId, showtimeId)) {
                redirectAttributes.addFlashAttribute("error", "The selected seat is already booked!");
                return "redirect:/seats/showtime/" + showtimeId + "/my-seats";
            }

            seatService.swapSeatAllocation(seatId, newSeatId, showtimeId);
            redirectAttributes.addFlashAttribute("success", "Seat updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update seat: " + e.getMessage());
        }
        return "redirect:/seats/showtime/" + showtimeId + "/my-seats";
    }

    //  Reset all bookings for showtime
    @PostMapping("/showtime/{showtimeId}/reset")
    public String resetShowtimeBookings(@PathVariable Integer showtimeId,
                                        RedirectAttributes redirectAttributes) {
        try {
            seatService.resetAllocationsForShowtime(showtimeId);
            redirectAttributes.addFlashAttribute("success", "All bookings reset successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to reset bookings: " + e.getMessage());
        }
        return "redirect:/seats/showtime/" + showtimeId + "/my-seats";
    }

    // Quick seat selection
    @PostMapping("/showtime/{showtimeId}/quick-book")
    public String quickBookSeat(@PathVariable Integer showtimeId,
                                @RequestParam Integer seatId,
                                @RequestParam String category,
                                @RequestParam String layout,
                                RedirectAttributes redirectAttributes) {
        try {
            if (seatService.isSeatBookedForShowtime(seatId, showtimeId)) {
                redirectAttributes.addFlashAttribute("error", "Seat is already booked!");
            } else {
                seatService.allocateSeatForShowtime(seatId, showtimeId, "booked");
                redirectAttributes.addFlashAttribute("success", "Seat booked successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to book seat: " + e.getMessage());
        }
        return "redirect:/seats/showtime/" + showtimeId +
                "/category/" + category + "/layout/" + layout + "/seats";
    }

    //  Reset all seats (FIX CATEGORIES)
    @PostMapping("/admin/reset-all-seats")
    public String resetAllSeats(RedirectAttributes redirectAttributes) {
        try {
            seatService.resetAllSeats();
            redirectAttributes.addFlashAttribute("success", "All seats reset successfully with proper categories!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to reset seats: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    // Debug endpoint to check categories
    @GetMapping("/debug/categories/{hallId}")
    @ResponseBody
    public String debugCategories(@PathVariable Integer hallId) {
        List<String> categories = seatService.getAreasByHall(hallId);
        long boxSeatCount = seatService.getSeatsByHallAndCategory(hallId, "box").size();
        long standardSeatCount = seatService.getSeatsByHallAndCategory(hallId, "standard").size();

        return "Hall " + hallId + " - Categories: " + categories +
                ", Box seats: " + boxSeatCount +
                ", Standard seats: " + standardSeatCount;
    }

    // Legacy hall selection
    @GetMapping("/hall-selection")
    public String showHalls(Model model) {
        model.addAttribute("halls", seatService.getAllHalls());
        return "hallSelection";
    }

    // Get available seat count for showtime
    @GetMapping("/showtime/{showtimeId}/available-count")
    @ResponseBody
    public String getAvailableSeatCount(@PathVariable Integer showtimeId) {
        try {
            int availableCount = seatService.getAvailableSeatCountForShowtime(showtimeId);
            int bookedCount = seatService.getBookedSeatCountForShowtime(showtimeId);
            return "{\"available\": " + availableCount + ", \"booked\": " + bookedCount + "}";
        } catch (Exception e) {
            return "{\"error\": \"Failed to get seat count\"}";
        }
    }

    //  Check seat availability
    @GetMapping("/showtime/{showtimeId}/seat/{seatId}/availability")
    @ResponseBody
    public String checkSeatAvailability(@PathVariable Integer showtimeId,
                                        @PathVariable Integer seatId) {
        try {
            boolean isAvailable = !seatService.isSeatBookedForShowtime(seatId, showtimeId);
            return "{\"available\": " + isAvailable + "}";
        } catch (Exception e) {
            return "{\"error\": \"Failed to check availability\"}";
        }
    }

    //  User seat management page
    @GetMapping("/manage")
    public String userSeatManagement(Model model) {
        List<Hall> halls = seatService.getAllHalls();
        model.addAttribute("halls", halls);
        return "user/seatManagement";
    }

    //  User CCCreate seat
    @PostMapping("/hall/{hallId}/create-seat")
    public String userCreateSeat(@PathVariable Integer hallId,
                                 @RequestParam String seatNumber,
                                 @RequestParam String type,
                                 @RequestParam String category,
                                 @RequestParam String layout,
                                 @RequestParam BigDecimal price,
                                 @RequestParam(defaultValue = "available") String status,
                                 @RequestParam(defaultValue = "1") int rowNum,
                                 @RequestParam(defaultValue = "1") int colNum,
                                 RedirectAttributes redirectAttributes) {
        try {
            seatService.createSeat(hallId, seatNumber, type, category, layout, price, status, rowNum, colNum);
            redirectAttributes.addFlashAttribute("success", "Seat '" + seatNumber + "' created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create seat: " + e.getMessage());
        }
        return "redirect:/seats/manage";
    }

    // 20. User view hall seats for management
    @GetMapping("/hall/{hallId}/manage-seats")
    public String userManageHallSeats(@PathVariable Integer hallId, Model model) {
        Hall hall = seatService.getHallById(hallId);
        List<Seat> seats = seatService.getSeatsByHall(hallId);
        model.addAttribute("hall", hall);
        model.addAttribute("seats", seats);
        return "user/manageHallSeats";
    }


    // 22. User delete seat
    @PostMapping("/seat/{seatId}/delete")
    public String userDeleteSeat(@PathVariable Integer seatId,
                                 @RequestParam Integer hallId,
                                 RedirectAttributes redirectAttributes) {
        try {
            Seat seat = seatService.getSeatById(seatId);
            String seatNumber = seat.getSeatNumber();
            seatService.deleteSeat(seatId);
            redirectAttributes.addFlashAttribute("success", "Seat '" + seatNumber + "' deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete seat: " + e.getMessage());
        }
        return "redirect:/seats/hall/" + hallId + "/manage-seats";
    }

    // 23. User bulk operations
    @PostMapping("/hall/{hallId}/bulk-update-status")
    public String userBulkUpdateStatus(@PathVariable Integer hallId,
                                       @RequestParam("seatIds") List<Integer> seatIds,
                                       @RequestParam String newStatus,
                                       RedirectAttributes redirectAttributes) {
        try {
            seatService.bulkUpdateSeatStatus(hallId, seatIds, newStatus);
            redirectAttributes.addFlashAttribute("success", seatIds.size() + " seats updated to " + newStatus + " successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update seats: " + e.getMessage());
        }
        return "redirect:/seats/hall/" + hallId + "/manage-seats";
    }

    // 24. User bulk delete
    @PostMapping("/hall/{hallId}/bulk-delete")
    public String userBulkDelete(@PathVariable Integer hallId,
                                 @RequestParam("seatIds") List<Integer> seatIds,
                                 RedirectAttributes redirectAttributes) {
        try {
            seatService.bulkDeleteSeats(seatIds);
            redirectAttributes.addFlashAttribute("success", seatIds.size() + " seats deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete seats: " + e.getMessage());
        }
        return "redirect:/seats/hall/" + hallId + "/manage-seats";
    }

    // 21. User update seat
    @PostMapping("/seat/{seatId}/update")
    public String userUpdateSeat(@PathVariable Integer seatId,
                                 @RequestParam Integer hallId,
                                 @RequestParam(required = false) BigDecimal price,
                                 @RequestParam(required = false) String category,
                                 @RequestParam(required = false) String layout,
                                 @RequestParam(required = false) String type,
                                 @RequestParam(required = false) String status,
                                 RedirectAttributes redirectAttributes) {
        try {
            seatService.updateSeatDetails(seatId, price, category, layout, type, status);
            redirectAttributes.addFlashAttribute("success", "Seat updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update seat: " + e.getMessage());
        }
        return "redirect:/seats/hall/" + hallId + "/manage-seats";
    }
}