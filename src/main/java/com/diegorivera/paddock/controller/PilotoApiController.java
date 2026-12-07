package com.diegorivera.paddock.controller;

import com.diegorivera.paddock.service.PilotoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pilotos")
public class PilotoApiController {

    private final PilotoService pilotoService;

    public PilotoApiController(PilotoService pilotoService) {
        this.pilotoService = pilotoService;
    }

    @GetMapping
    public Object listar() {
        return pilotoService.listar();
    }
}