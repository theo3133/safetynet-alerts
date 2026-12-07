package com.safetynet.alerts.repository;

import com.safetynet.alerts.model.Firestation;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.model.SafetyNetData;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@Component
public class JsonDataStore {
    private final ObjectMapper objectMapper;
    private final Path file;
    private volatile SafetyNetData data;

    public JsonDataStore(ObjectMapper objectMapper, @Value("${safetynet.data-file}") String dataFile) {
        this.objectMapper = objectMapper;
        this.file = dataFile.isBlank() ? null : Path.of(dataFile).toAbsolutePath().normalize();

        try (InputStream input = file != null && Files.exists(file)
                ? Files.newInputStream(file)
                : new ClassPathResource("data.json").getInputStream()) {
            SafetyNetData initial = objectMapper.readValue(input, SafetyNetData.class);
            data = new SafetyNetData(List.copyOf(initial.persons()),
                    List.copyOf(initial.firestations()), List.copyOf(initial.medicalRecords()));
        } catch (IOException exception) {
            throw new IllegalStateException("Impossible de lire les données SafetyNet", exception);
        }
    }

    SafetyNetData data() {
        return data;
    }

    synchronized boolean changePersons(Predicate<List<Person>> change) {
        List<Person> persons = new ArrayList<>(data.persons());
        if (!change.test(persons)) {
            return false;
        }
        save(new SafetyNetData(List.copyOf(persons), data.firestations(), data.medicalRecords()));
        return true;
    }

    synchronized boolean changeFirestations(Predicate<List<Firestation>> change) {
        List<Firestation> stations = new ArrayList<>(data.firestations());
        if (!change.test(stations)) {
            return false;
        }
        save(new SafetyNetData(data.persons(), List.copyOf(stations), data.medicalRecords()));
        return true;
    }

    synchronized boolean changeMedicalRecords(Predicate<List<MedicalRecord>> change) {
        List<MedicalRecord> records = new ArrayList<>(data.medicalRecords());
        if (!change.test(records)) {
            return false;
        }
        save(new SafetyNetData(data.persons(), data.firestations(), List.copyOf(records)));
        return true;
    }

    private void save(SafetyNetData updated) {
        if (file != null) {
            try {
                Files.createDirectories(file.getParent());
                Path temporaryFile = Files.createTempFile(file.getParent(), "safetynet-", ".json");
                try {
                    objectMapper.writerWithDefaultPrettyPrinter().writeValue(temporaryFile.toFile(), updated);
                    Files.move(temporaryFile, file, StandardCopyOption.ATOMIC_MOVE,
                            StandardCopyOption.REPLACE_EXISTING);
                } finally {
                    Files.deleteIfExists(temporaryFile);
                }
            } catch (IOException exception) {
                throw new IllegalStateException("Impossible d’enregistrer les données SafetyNet", exception);
            }
        }
        data = updated;
    }
}
