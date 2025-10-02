package com.sliit.seatmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // Root path → user landing
    @GetMapping({"/", ""})
    public String root() {
        return "redirect:/seats/land";
    }
}



