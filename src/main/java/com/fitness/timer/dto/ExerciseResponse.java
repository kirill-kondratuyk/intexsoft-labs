package com.fitness.timer.dto;

public class ExerciseResponse {

    private Long id;
    private String name;
    private int durationSeconds;

    public ExerciseResponse(Long id, String name, int durationSeconds) {
        this.id = id;
        this.name = name;
        this.durationSeconds = durationSeconds;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }
}
