package com.notifyme.customersupport.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/customer")
    public String customerPage() {
        return "customer"; // Spring looks in src/main/resources/templates/customer.html
    }
}
