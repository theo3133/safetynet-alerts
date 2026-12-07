package com.safetynet.alerts.repository;

import com.safetynet.alerts.model.MedicalRecord;
import org.springframework.stereotype.Repository;
import com.safetynet.alerts.model.Person;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class MedicalRecordRepository {

    private final JsonDataStore dataStore;

    public MedicalRecordRepository(JsonDataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<MedicalRecord> getMedicalRecords() {
        return dataStore.data().medicalRecords();
    }

    public MedicalRecord addMedicalRecord(MedicalRecord medicalRecord) {
        dataStore.changeMedicalRecords(items -> items.add(medicalRecord));
        return medicalRecord;
    }

    public MedicalRecord updateMedicalRecord(MedicalRecord updatedMedicalRecord) {
        boolean updated = dataStore.changeMedicalRecords(items -> {
            for (int index = 0;
                 index < items.size();
                 index++) {

                MedicalRecord existingMedicalRecord =
                        items.get(index);

                boolean sameFirstName = existingMedicalRecord.firstName()
                        .equals(updatedMedicalRecord.firstName());
                boolean sameLastName = existingMedicalRecord.lastName()
                        .equals(updatedMedicalRecord.lastName());

                if (sameFirstName && sameLastName) {
                    items.set(index, updatedMedicalRecord);
                    return true;
                }
            }
            return false;
        });
        return updated ? updatedMedicalRecord : null;
    }

    public boolean deleteMedicalRecord(MedicalRecord medicalRecord) {
        return dataStore.changeMedicalRecords(items -> items.removeIf(existingMedicalRecord ->
                existingMedicalRecord.firstName()
                        .equals(medicalRecord.firstName())
                        && existingMedicalRecord.lastName()
                        .equals(medicalRecord.lastName())));
    }

    private int calculateAge(String birthdate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        LocalDate birthDate = LocalDate.parse(birthdate, formatter);
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    public Map<String, Integer> findAgesByPersons(List<Person> persons) {
        Map<String, Integer> ages = new HashMap<>();

        for (Person person : persons) {
            for (MedicalRecord medicalRecord : getMedicalRecords()) {

                boolean sameFirstName =
                        person.firstName().equals(medicalRecord.firstName());

                boolean sameLastName =
                        person.lastName().equals(medicalRecord.lastName());

                if (sameFirstName && sameLastName) {
                    int age = calculateAge(medicalRecord.birthdate());
                    String identity =
                            person.firstName() + " " + person.lastName();

                    ages.put(identity, age);
                    break;
                }
            }
        }

        return ages;
    }

    public List<String> findMedicationsByPerson(Person person) {
        for (MedicalRecord medicalRecord : getMedicalRecords()) {

            boolean sameFirstName = person.firstName().equals(medicalRecord.firstName());
            boolean sameLastName = person.lastName().equals(medicalRecord.lastName());
            if (sameFirstName && sameLastName) {
                return medicalRecord.medications();
            }
        }
        return List.of();
    }

    public List<String> findAllergieByPerson(Person person) {
        for (MedicalRecord medicalRecord : getMedicalRecords()) {

            boolean sameFirstName = person.firstName().equals(medicalRecord.firstName());
            boolean sameLastName = person.lastName().equals(medicalRecord.lastName());
            if (sameFirstName && sameLastName) {
                return medicalRecord.allergies();
            }
        }
        return List.of();
    }
}
