package com.example.hrm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MainApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void hrAdminCanLoginCreateEmployeeAndReadDashboard() throws Exception {
        String token = login("hr@demo.local", "password");

        Map<String, Object> employee = Map.ofEntries(
            Map.entry("employeeId", "EMP-9900"),
            Map.entry("firstName", "Taylor"),
            Map.entry("lastName", "Morgan"),
            Map.entry("workEmail", "taylor.morgan@demo.local"),
            Map.entry("startDate", "2026-01-05"),
            Map.entry("jobTitle", "People Operations Specialist"),
            Map.entry("employmentType", "FULL_TIME"),
            Map.entry("weeklyWorkingHours", 40),
            Map.entry("status", "ACTIVE")
        );

        mockMvc.perform(post("/api/employees")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(employee)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.fullName").value("Taylor Morgan"));

        mockMvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.activeEmployees", greaterThanOrEqualTo(1)));

        mockMvc.perform(get("/api/absences").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/time-entries/monthly").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/documents").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
    }

    @Test
    void employeeCannotReadAuditLog() throws Exception {
        String token = login("employee@demo.local", "password");

        mockMvc.perform(get("/api/audit-logs").header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
    }

    private String login(String username, String password) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("username", username, "password", password));
        String response = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
        return objectMapper.readTree(response).get("token").asText();
    }
}
