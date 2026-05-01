package com.sga.sistema_gestion_academica.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/docente")
public class DocenteController {

    @GetMapping
    public String dashboard() {
        return "docente/dashboard";
    }
}
