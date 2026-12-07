package com.safetynet.alerts;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
@SpringBootTest
@AutoConfigureMockMvc
public class CommunityEmailControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnEmptyListForUnknownCity() throws Exception {
        mockMvc.perform(get("/communityEmail").param("city", "VilleInconnue")).andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void shouldReturnEmailsForKnownCity() throws Exception {
        mockMvc.perform(get("/communityEmail").param("city", "Culver"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(hasItem("jaboyd@email.com")));
    }

}
