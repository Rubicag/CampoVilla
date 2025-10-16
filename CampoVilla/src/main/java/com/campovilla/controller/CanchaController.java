package com.campovilla.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cancha")
public class CanchaController {
    @GetMapping
    public String index() {
        return "cancha";
    }
}
