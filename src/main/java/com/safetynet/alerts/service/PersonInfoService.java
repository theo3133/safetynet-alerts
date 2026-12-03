package com.safetynet.alerts.service;

import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.repository.MedicalRecordRepository;
import com.safetynet.alerts.repository.PersonRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class PersonInfoService {
    private final PersonRepository personRepository;
    private final MedicalRecordRepository medicalRecordRepository;

    public PersonInfoService(PersonRepository personRepository,
                             MedicalRecordRepository medicalRecordRepository) {
        this.personRepository = personRepository;
        this.medicalRecordRepository = medicalRecordRepository;
    }

    public List<ResidentInfo> findByLastName(String lastName) {
        List<Person> persons = personRepository.getPersons().stream()
                .filter(person -> lastName.equalsIgnoreCase(person.lastName()))
                .toList();
        Map<String, Integer> ages = medicalRecordRepository.findAgesByPersons(persons);

        List<ResidentInfo> residents = new ArrayList<>();
        for (Person person : persons) {
            String identity = person.firstName() + " " + person.lastName();
            residents.add(new ResidentInfo(
                    person.firstName(), person.lastName(), person.address(),
                    ages.get(identity), person.email(),
                    medicalRecordRepository.findMedicationsByPerson(person),
                    medicalRecordRepository.findAllergieByPerson(person)
            ));
        }
        return residents;
    }

    public record ResidentInfo(String firstName, String lastName, String address,
                               Integer age, String email, List<String> medications,
                               List<String> allergies) {
    }
}
