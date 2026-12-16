package com.diegorivera.paddock.controller;

import com.diegorivera.paddock.service.EscuderiaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/escuderias")
public class EscuderiaApiController {

    private final EscuderiaService escuderiaService;

    public EscuderiaApiController(EscuderiaService escuderiaService) {
        this.escuderiaService = escuderiaService;
    }

    @GetMapping
    public Object listar() {
        return escuderiaService.listar();
    }
}