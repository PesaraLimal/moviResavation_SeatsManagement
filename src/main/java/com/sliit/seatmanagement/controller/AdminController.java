package com.sliit.seatmanagement.controller;

import com.sliit.seatmanagement.entity.Hall;
import com.sliit.seatmanagement.entity.Seat;
import com.sliit.seatmanagement.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private SeatService seatService;

    // Admin Dashboard
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("halls", seatService.getAllHalls());
        return "admin/dashboard";
    }

    // Manage Halls
    @GetMapping("/halls")
    public String manageHalls(Model model) {
        model.addAttribute("halls", seatService.getAllHalls());
        model.addAttribute("newHall", new Hall());
        return "admin/manageHalls";
    }

    // Create Hall
    @PostMapping("/halls/create")
    public String createHall(@ModelAttribute Hall hall) {
        seatService.createHall(hall);
        return "redirect:/admin/halls";
    }

    // Delete Hall
    @PostMapping("/halls/{hallId}/delete")
    public String deleteHall(@PathVariable Integer hallId) {
        seatService.deleteHall(hallId);
        return "redirect:/admin/halls";
    }

    // Reset Hall Layout
    @PostMapping("/halls/{hallId}/reset")
    public String resetHallLayout(@PathVariable Integer hallId) {
        seatService.resetHallLayout(hallId);
        return "redirect:/admin/halls";
    }

    // View Hall Seats
    @GetMapping("/halls/{hallId}/seats")
    public String viewHallSeats(@PathVariable Integer hallId, Model model) {
        Hall hall = seatService.getHallById(hallId);
        List<Seat> seats = seatService.getSeatsByHall(hallId);
        model.addAttribute("hall", hall);
        model.addAttribute("seats", seats);
        return "admin/hallSeats";
    }

    // Block Seat
    @PostMapping("/seats/{seatId}/block")
    public String blockSeat(@PathVariable Integer seatId,
                            @RequestParam Integer hallId) {
        seatService.blockSeat(seatId);
        return "redirect:/admin/halls/" + hallId + "/seats";
    }

    // Unblock Seat
    @PostMapping("/seats/{seatId}/unblock")
    public String unblockSeat(@PathVariable Integer seatId,
                              @RequestParam Integer hallId) {
        seatService.unblockSeat(seatId);
        return "redirect:/admin/halls/" + hallId + "/seats";
    }

    // Seat Management Main Page
    @GetMapping("/seat-management")
    public String seatManagement(Model model) {
        model.addAttribute("halls", seatService.getAllHalls());
        return "admin/seatManagement";
    }

    // Update seat details (price/category/layout/type/status)
    @PostMapping("/seats/{seatId}/update")
    public String updateSeat(@PathVariable Integer seatId,
                             @RequestParam Integer hallId,
                             @RequestParam(required = false) java.math.BigDecimal price,
                             @RequestParam(required = false) String category,
                             @RequestParam(required = false) String layout,
                             @RequestParam(required = false) String type,
                             @RequestParam(required = false) String status) {
        seatService.updateSeatDetails(seatId, price, category, layout, type, status);
        return "redirect:/admin/halls/" + hallId + "/seats";
    }

    // Bulk block seats
    @PostMapping("/halls/{hallId}/seats/bulk-block")
    public String bulkBlock(@PathVariable Integer hallId,
                            @RequestParam("seatIds") java.util.List<Integer> seatIds) {
        System.out.println("=== BULK BLOCK REQUEST ===");
        System.out.println("Hall ID: " + hallId);
        System.out.println("Seat IDs: " + seatIds);
        System.out.println("Seat IDs count: " + (seatIds != null ? seatIds.size() : "null"));
        
        try {
            seatService.bulkUpdateSeatStatus(hallId, seatIds, "blocked");
            System.out.println("Bulk block completed successfully");
        } catch (Exception e) {
            System.err.println("Error in bulk block: " + e.getMessage());
            e.printStackTrace();
        }
        
        return "redirect:/admin/halls/" + hallId + "/seats";
    }

    // Bulk unblock seats
    @PostMapping("/halls/{hallId}/seats/bulk-unblock")
    public String bulkUnblock(@PathVariable Integer hallId,
                              @RequestParam("seatIds") java.util.List<Integer> seatIds) {
        System.out.println("=== BULK UNBLOCK REQUEST ===");
        System.out.println("Hall ID: " + hallId);
        System.out.println("Seat IDs: " + seatIds);
        System.out.println("Seat IDs count: " + (seatIds != null ? seatIds.size() : "null"));
        
        try {
            seatService.bulkUpdateSeatStatus(hallId, seatIds, "available");
            System.out.println("Bulk unblock completed successfully");
        } catch (Exception e) {
            System.err.println("Error in bulk unblock: " + e.getMessage());
            e.printStackTrace();
        }
        
        return "redirect:/admin/halls/" + hallId + "/seats";
    }

    // Delete single seat
    @PostMapping("/seats/{seatId}/delete")
    public String deleteSeat(@PathVariable Integer seatId,
                             @RequestParam Integer hallId) {
        seatService.deleteSeat(seatId);
        return "redirect:/admin/halls/" + hallId + "/seats";
    }

    // Bulk update prices by category and optional layout
    @PostMapping("/halls/{hallId}/seats/bulk-price")
    public String bulkUpdatePrices(@PathVariable Integer hallId,
                                   @RequestParam String category,
                                   @RequestParam(required = false) String layout,
                                   @RequestParam java.math.BigDecimal price) {
        seatService.bulkUpdatePrices(hallId, category, layout, price);
        return "redirect:/admin/halls/" + hallId + "/seats";
    }

    // Create new seat
    @PostMapping("/halls/{hallId}/seats/create")
    public String createSeat(@PathVariable Integer hallId,
                             @RequestParam String seatNumber,
                             @RequestParam String type,
                             @RequestParam String category,
                             @RequestParam String layout,
                             @RequestParam java.math.BigDecimal price,
                             @RequestParam(defaultValue = "available") String status,
                             @RequestParam(defaultValue = "1") int rowNum,
                             @RequestParam(defaultValue = "1") int colNum) {
        seatService.createSeat(hallId, seatNumber, type, category, layout, price, status, rowNum, colNum);
        return "redirect:/admin/halls/" + hallId + "/seats";
    }

    // Bulk delete seats
    @PostMapping("/halls/{hallId}/seats/bulk-delete")
    public String bulkDeleteSeats(@PathVariable Integer hallId,
                                  @RequestParam("seatIds") java.util.List<Integer> seatIds) {
        System.out.println("=== BULK DELETE REQUEST ===");
        System.out.println("Hall ID: " + hallId);
        System.out.println("Seat IDs: " + seatIds);
        System.out.println("Seat IDs count: " + (seatIds != null ? seatIds.size() : "null"));
        
        try {
            seatService.bulkDeleteSeats(seatIds);
            System.out.println("Bulk delete completed successfully");
        } catch (Exception e) {
            System.err.println("Error in bulk delete: " + e.getMessage());
            e.printStackTrace();
        }
        
        return "redirect:/admin/halls/" + hallId + "/seats";
    }
}