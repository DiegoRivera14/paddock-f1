package com.diegorivera.paddock.controller;

import com.diegorivera.paddock.service.ClasificacionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clasificacion")
public class ClasificacionApiController {

    private final ClasificacionService clasificacionService;

    public ClasificacionApiController(ClasificacionService clasificacionService) {
        this.clasificacionService = clasificacionService;
    }

    @GetMapping
    public Object clasificacion(@RequestParam(defaultValue = "pilotos") String tipo) {
        if (tipo.equals("constructores")) {
            return clasificacionService.clasificacionEscuderias();
        }
        return clasificacionService.clasificacionPilotos();
    }
}