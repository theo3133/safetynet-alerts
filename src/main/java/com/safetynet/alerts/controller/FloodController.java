package com.safetynet.alerts.controller;

import com.safetynet.alerts.service.FloodService;
import com.safetynet.alerts.service.FloodService.Household;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class FloodController {
    private static final Logger logger = LoggerFactory.getLogger(FloodController.class);
    private final FloodService floodService;

    public FloodController(FloodService floodService) {
        this.floodService = floodService;
    }

    @GetMapping("/flood/stations")
    public List<Household> getHouseholds(@RequestParam("stations") List<String> stations) {
        logger.info("Requête entrante : GET /flood/stations");
        List<Household> households = floodService.findHouseholds(stations);
        logger.info("Réponse sortante : GET /flood/stations - {} foyer(s)", households.size());
        return households;
    }
}
