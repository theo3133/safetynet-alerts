package com.safetynet.alerts.service;

import com.safetynet.alerts.dto.Fire;
import com.safetynet.alerts.repository.FirestationRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Service
public class FloodService {
    private final FirestationRepository firestationRepository;
    private final FireService fireService;

    public FloodService(FirestationRepository firestationRepository, FireService fireService) {
        this.firestationRepository = firestationRepository;
        this.fireService = fireService;
    }

    public List<Household> findHouseholds(List<String> stationNumbers) {
        Set<String> addresses = new TreeSet<>();
        for (String stationNumber : stationNumbers) {
            addresses.addAll(firestationRepository.findAddressesByStation(stationNumber));
        }

        List<Household> households = new ArrayList<>();
        for (String address : addresses) {
            List<FloodResident> residents = new ArrayList<>();
            for (Fire resident : fireService.listeHabitant(address)) {
                residents.add(new FloodResident(
                        resident.firstName(), resident.lastName(), resident.numeroPhone(),
                        resident.age(), resident.medication(), resident.allergie()
                ));
            }
            if (!residents.isEmpty()) {
                households.add(new Household(address, residents));
            }
        }
        return households;
    }

    public record Household(String address, List<FloodResident> residents) {
    }

    public record FloodResident(String firstName, String lastName, String phone,
                                Integer age, List<String> medications, List<String> allergies) {
    }
}
