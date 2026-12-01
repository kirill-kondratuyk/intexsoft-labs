package com.fitness.timer.controller;

import com.fitness.timer.dto.ExerciseRequest;
import com.fitness.timer.dto.SessionResponse;
import com.fitness.timer.service.WorkoutService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sessions")
public class WorkoutController {

    private final WorkoutService workoutService;

    public WorkoutController(WorkoutService workoutService) {
        this.workoutService = workoutService;
    }

    @PostMapping
    public ResponseEntity<SessionResponse> createSession() {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutService.createSession());
    }

    @PostMapping("/{id}/exercises")
    public ResponseEntity<SessionResponse> addExercise(@PathVariable Long id,
                                                       @Valid @RequestBody ExerciseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutService.addExercise(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SessionResponse> getSession(@PathVariable Long id) {
        return ResponseEntity.ok(workoutService.getSession(id));
    }

    @PatchMapping("/{id}/finish")
    public ResponseEntity<SessionResponse> finishSession(@PathVariable Long id) {
        return ResponseEntity.ok(workoutService.finishSession(id));
    }
}
