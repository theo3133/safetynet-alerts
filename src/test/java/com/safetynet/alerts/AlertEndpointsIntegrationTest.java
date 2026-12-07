package com.safetynet.alerts;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AlertEndpointsIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void stationCoverageCountsAdultsAndChildren() throws Exception {
        mockMvc.perform(get("/firestation").param("stationNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.personSimplified.length()").value(6))
                .andExpect(jsonPath("$.countAdult").value(5))
                .andExpect(jsonPath("$.countChild").value(1));
    }

    @Test
    void childAlertSeparatesChildrenFromOtherResidents() throws Exception {
        mockMvc.perform(get("/childAlert").param("address", "1509 Culver St"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.child[*].firstName").value(containsInAnyOrder("Tenley", "Roger")))
                .andExpect(jsonPath("$.membreFoyer.length()").value(3));
    }

    @Test
    void childAlertReturnsAnEmptyChildListWhenNoneLiveThere() throws Exception {
        mockMvc.perform(get("/childAlert").param("address", "644 Gershwin Cir"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.child").isEmpty());
    }

    @Test
    void phoneAlertReturnsEachNumberOnce() throws Exception {
        mockMvc.perform(get("/phoneAlert").param("firestation", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(containsInAnyOrder(
                        "841-874-7784", "841-874-7462", "841-874-6512", "841-874-8547"
                )));
    }

    @Test
    void fireReturnsStationAndMedicalDetails() throws Exception {
        mockMvc.perform(get("/fire").param("address", "1509 Culver St"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[?(@.firstName == 'John')].numeroStation").value(hasItem("3")))
                .andExpect(jsonPath("$[?(@.firstName == 'John')].allergie[0]").value(hasItem("nillacilan")));
    }

    @Test
    void personInfoReturnsAllResidentsWithTheRequestedLastName() throws Exception {
        mockMvc.perform(get("/personInfo").param("lastName", "Boyd"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[*].lastName").value(everyItem(is("Boyd"))))
                .andExpect(jsonPath("$[?(@.firstName == 'John')].email").value(hasItem("jaboyd@email.com")));
    }

    @Test
    void floodGroupsResidentsByAddressWithoutRepeatingHouseholds() throws Exception {
        mockMvc.perform(get("/flood/stations").param("stations", "1,3,3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(7))
                .andExpect(jsonPath("$[?(@.address == '1509 Culver St')].residents[*].firstName")
                        .value(containsInAnyOrder("John", "Jacob", "Tenley", "Roger", "Felicia")));
    }
}
