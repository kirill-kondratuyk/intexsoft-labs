package com.fitness.timer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.timer.dto.ExerciseRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WorkoutFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullWorkoutLifecycle() throws Exception {
        String created = mockMvc.perform(post("/api/v1/sessions"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.startTime").exists())
                .andReturn().getResponse().getContentAsString();

        long sessionId = objectMapper.readTree(created).get("id").asLong();

        ExerciseRequest request = new ExerciseRequest();
        request.setName("PushUps");
        request.setDurationSeconds(45);

        mockMvc.perform(post("/api/v1/sessions/{id}/exercises", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalDurationSeconds").value(45));

        mockMvc.perform(get("/api/v1/sessions/{id}", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exercises.length()").value(1))
                .andExpect(jsonPath("$.totalDurationSeconds").value(45));

        mockMvc.perform(patch("/api/v1/sessions/{id}/finish", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endTime").exists());

        mockMvc.perform(patch("/api/v1/sessions/{id}/finish", sessionId))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/sessions/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidExerciseRejected() throws Exception {
        String created = mockMvc.perform(post("/api/v1/sessions"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long sessionId = objectMapper.readTree(created).get("id").asLong();

        mockMvc.perform(post("/api/v1/sessions/{id}/exercises", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"durationSeconds\":-5}"))
                .andExpect(status().isBadRequest());
    }
}
