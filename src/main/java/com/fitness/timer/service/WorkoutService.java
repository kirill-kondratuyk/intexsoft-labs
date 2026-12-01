package com.fitness.timer.service;

import com.fitness.timer.domain.Exercise;
import com.fitness.timer.domain.WorkoutSession;
import com.fitness.timer.dto.ExerciseRequest;
import com.fitness.timer.dto.ExerciseResponse;
import com.fitness.timer.dto.SessionResponse;
import com.fitness.timer.repository.ExerciseRepository;
import com.fitness.timer.repository.WorkoutSessionRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
public class WorkoutService {

    private final WorkoutSessionRepository sessionRepository;
    private final ExerciseRepository exerciseRepository;

    public WorkoutService(WorkoutSessionRepository sessionRepository,
                          ExerciseRepository exerciseRepository) {
        this.sessionRepository = sessionRepository;
        this.exerciseRepository = exerciseRepository;
    }

    @Transactional
    public SessionResponse createSession() {
        WorkoutSession session = new WorkoutSession();
        session.setStartTime(Instant.now());
        session.setTotalDurationSeconds(0);
        return SessionResponse.from(sessionRepository.save(session));
    }

    @Transactional
    public SessionResponse addExercise(Long sessionId, ExerciseRequest request) {
        WorkoutSession session = getSessionOrThrow(sessionId);
        if (session.getEndTime() != null) {
            throw new IllegalStateException("Cannot add exercise to a finished session");
        }
        Exercise exercise = new Exercise();
        exercise.setName(request.getName());
        exercise.setDurationSeconds(request.getDurationSeconds());
        exercise.setSession(session);
        exerciseRepository.saveAndFlush(exercise);
        session.addExercise(exercise);
        recalculateDuration(session);
        return SessionResponse.from(sessionRepository.save(session));
    }

    @Transactional(readOnly = true)
    public SessionResponse getSession(Long sessionId) {
        WorkoutSession session = getSessionOrThrow(sessionId);
        long computed = session.getExercises().stream()
                .mapToLong(Exercise::getDurationSeconds)
                .sum();
        return new SessionResponse(session.getId(), session.getStartTime(), session.getEndTime(),
                computed, session.getExercises().stream()
                .map(e -> new ExerciseResponse(e.getId(), e.getName(), e.getDurationSeconds()))
                .toList());
    }

    @Transactional
    public SessionResponse finishSession(Long sessionId) {
        WorkoutSession session = getSessionOrThrow(sessionId);
        if (session.getEndTime() != null) {
            throw new IllegalStateException("Session is already finished");
        }
        Instant now = Instant.now();
        session.setEndTime(now);
        session.setTotalDurationSeconds(Duration.between(session.getStartTime(), now).getSeconds());
        return SessionResponse.from(sessionRepository.save(session));
    }

    private void recalculateDuration(WorkoutSession session) {
        long total = session.getExercises().stream()
                .mapToLong(Exercise::getDurationSeconds)
                .sum();
        session.setTotalDurationSeconds(total);
    }

    private WorkoutSession getSessionOrThrow(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("Session not found: " + sessionId));
    }
}
