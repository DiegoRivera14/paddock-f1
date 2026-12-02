package com.diegorivera.paddock.controller;

import com.diegorivera.paddock.service.CalendarioService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

/**
 * Calendario de la temporada ("/calendario") y página de cada circuito
 * ("/circuitos/{id}", con el id de la API, por ejemplo "albert_park").
 */
@Controller
public class CalendarioController {

    private final CalendarioService calendarioService;

    public CalendarioController(CalendarioService calendarioService) {
        this.calendarioService = calendarioService;
    }

    @GetMapping("/calendario")
    public String calendario(Model model) {
        model.addAttribute("carreras", calendarioService.calendario());
        model.addAttribute("temporada", calendarioService.temporada());
        return "calendario";
    }

    // No hay un listado aparte de circuitos: se llega a ellos desde el calendario
    @GetMapping("/circuitos")
    public String circuitos() {
        return "redirect:/calendario";
    }

    @GetMapping("/circuitos/{id}")
    public String circuito(@PathVariable String id, Model model) {
        model.addAttribute("circuito", calendarioService.circuito(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Circuito no encontrado")));
        return "circuito";
    }
}
