package com.fitness.timer.dto;

import com.fitness.timer.domain.WorkoutSession;

import java.time.Instant;
import java.util.List;

public class SessionResponse {

    private Long id;
    private Instant startTime;
    private Instant endTime;
    private long totalDurationSeconds;
    private List<ExerciseResponse> exercises;

    public static SessionResponse from(WorkoutSession session) {
        List<ExerciseResponse> exerciseResponses = session.getExercises().stream()
                .map(e -> new ExerciseResponse(e.getId(), e.getName(), e.getDurationSeconds()))
                .toList();
        return new SessionResponse(session.getId(), session.getStartTime(), session.getEndTime(),
                session.getTotalDurationSeconds(), exerciseResponses);
    }

    public SessionResponse(Long id, Instant startTime, Instant endTime,
                           long totalDurationSeconds, List<ExerciseResponse> exercises) {
        this.id = id;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalDurationSeconds = totalDurationSeconds;
        this.exercises = exercises;
    }

    public Long getId() {
        return id;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public long getTotalDurationSeconds() {
        return totalDurationSeconds;
    }

    public List<ExerciseResponse> getExercises() {
        return exercises;
    }
}
