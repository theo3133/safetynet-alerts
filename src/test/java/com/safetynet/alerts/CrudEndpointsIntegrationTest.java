package com.safetynet.alerts;

import com.safetynet.alerts.model.SafetyNetData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CrudEndpointsIntegrationTest {
    @TempDir
    static Path directory;

    @DynamicPropertySource
    static void useTemporaryJson(DynamicPropertyRegistry registry) {
        registry.add("safetynet.data-file", () -> directory.resolve("data.json").toString());
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private SafetyNetData savedData() {
        return objectMapper.readValue(directory.resolve("data.json").toFile(), SafetyNetData.class);
    }

    @Test
    void personCanBeCreatedUpdatedAndDeleted() throws Exception {
        String person = """
                {"firstName":"Nora","lastName":"TestCrud","address":"1 Test Avenue",
                 "city":"TestCity","zip":"12345","phone":"0102030405","email":"nora@example.test"}
                """;
        mockMvc.perform(post("/person").contentType(APPLICATION_JSON).content(person))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.firstName").value("Nora"));
        mockMvc.perform(post("/person").contentType(APPLICATION_JSON).content(person))
                .andExpect(status().isConflict());

        String updated = person.replace("nora@example.test", "nora.new@example.test");
        mockMvc.perform(put("/person").contentType(APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("nora.new@example.test"));
        mockMvc.perform(get("/personInfo").param("lastName", "TestCrud"))
                .andExpect(jsonPath("$[0].email").value("nora.new@example.test"));
        assertTrue(savedData().persons().stream()
                .anyMatch(personSaved -> "nora.new@example.test".equals(personSaved.email())));

        mockMvc.perform(delete("/person").contentType(APPLICATION_JSON).content(person))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
        mockMvc.perform(get("/personInfo").param("lastName", "TestCrud"))
                .andExpect(content().json("[]"));
        assertTrue(savedData().persons().stream()
                .noneMatch(personSaved -> "TestCrud".equals(personSaved.lastName())));
        mockMvc.perform(put("/person").contentType(APPLICATION_JSON).content(updated))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/person").contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void firestationMappingCanBeCreatedUpdatedAndDeleted() throws Exception {
        String mapping = """
                {"address":"1 Test Station Avenue","station":"91"}
                """;
        mockMvc.perform(post("/firestation").contentType(APPLICATION_JSON).content(mapping))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.station").value("91"));
        mockMvc.perform(post("/firestation").contentType(APPLICATION_JSON).content(mapping))
                .andExpect(status().isConflict());

        String updated = mapping.replace("91", "92");
        mockMvc.perform(put("/firestation").contentType(APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.station").value("92"));
        assertTrue(savedData().firestations().stream()
                .anyMatch(station -> "1 Test Station Avenue".equals(station.address())
                        && "92".equals(station.station())));
        mockMvc.perform(delete("/firestation").contentType(APPLICATION_JSON)
                        .content("""
                                {"address":"1 Test Station Avenue"}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
        mockMvc.perform(put("/firestation").contentType(APPLICATION_JSON).content(updated))
                .andExpect(status().isNotFound());
    }

    @Test
    void firestationMappingCanBeDeletedByStationNumber() throws Exception {
        mockMvc.perform(post("/firestation").contentType(APPLICATION_JSON)
                        .content("""
                                {"address":"2 Test Station Avenue","station":"93"}
                                """))
                .andExpect(status().is2xxSuccessful());

        String byStation = """
                {"station":"93"}
                """;
        mockMvc.perform(delete("/firestation").contentType(APPLICATION_JSON).content(byStation))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
        mockMvc.perform(delete("/firestation").contentType(APPLICATION_JSON).content(byStation))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/firestation").contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void medicalRecordCanBeCreatedUpdatedAndDeleted() throws Exception {
        String record = """
                {"firstName":"Nora","lastName":"TestMedical","birthdate":"01/15/1980",
                 "medications":[],"allergies":[]}
                """;
        mockMvc.perform(post("/medicalRecord").contentType(APPLICATION_JSON).content(record))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.firstName").value("Nora"));
        mockMvc.perform(post("/medicalRecord").contentType(APPLICATION_JSON).content(record))
                .andExpect(status().isConflict());

        String updated = record.replace("\"medications\":[]", "\"medications\":[\"test:5mg\"]");
        mockMvc.perform(put("/medicalRecord").contentType(APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.medications[0]").value("test:5mg"));
        assertTrue(savedData().medicalRecords().stream()
                .anyMatch(saved -> "TestMedical".equals(saved.lastName())
                        && saved.medications().contains("test:5mg")));
        mockMvc.perform(delete("/medicalRecord").contentType(APPLICATION_JSON).content(record))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
        mockMvc.perform(put("/medicalRecord").contentType(APPLICATION_JSON).content(updated))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/medicalRecord").contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }
}
