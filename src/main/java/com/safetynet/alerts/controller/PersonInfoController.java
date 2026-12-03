package com.safetynet.alerts.controller;

import com.safetynet.alerts.service.PersonInfoService;
import com.safetynet.alerts.service.PersonInfoService.ResidentInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PersonInfoController {
    private static final Logger logger = LoggerFactory.getLogger(PersonInfoController.class);
    private final PersonInfoService personInfoService;

    public PersonInfoController(PersonInfoService personInfoService) {
        this.personInfoService = personInfoService;
    }

    @GetMapping("/personInfo")
    public List<ResidentInfo> getPersonInfo(@RequestParam("lastName") String lastName) {
        logger.info("Requête entrante : GET /personInfo");
        List<ResidentInfo> residents = personInfoService.findByLastName(lastName);
        logger.info("Réponse sortante : GET /personInfo - {} habitant(s)", residents.size());
        return residents;
    }
}
