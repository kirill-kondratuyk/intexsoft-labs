"""Тесты модуля workout_timer (Лабораторная работа №9, Вариант 16).

Запуск:  python -m unittest discover tests

Все тесты используют dependency injection: время передается явно через
параметр current_time, поэтому тесты детерминированные (не flaky).
"""

import os
import sys
import unittest
from datetime import datetime, timedelta

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from workout_timer import (  # noqa: E402
    InvalidTimeError,
    NoActiveSetError,
    WorkoutNotStartedError,
    WorkoutTimer,
)

T0 = datetime(2026, 12, 2, 10, 0, 0)


def at(seconds: int) -> datetime:
    """Метка времени T0 + seconds."""
    return T0 + timedelta(seconds=seconds)


class TestIdealScenario(unittest.TestCase):
    """1. Идеальный сценарий: несколько подходов с разным временем."""

    def test_multiple_sets_correct_sums(self):
        t = WorkoutTimer()
        t.start_workout(at(0))

        t.start_set(at(10))
        d1 = t.stop_set(at(40))          # подход 1: 30 c
        t.start_set(at(70))               # отдых: 30 c
        d2 = t.stop_set(at(105))          # подход 2: 35 c
        t.start_set(at(135))              # отдых: 30 c
        d3 = t.stop_set(at(150))          # подход 3: 15 c

        summary = t.finish_workout(at(180))

        self.assertEqual(d1, timedelta(seconds=30))
        self.assertEqual(d2, timedelta(seconds=35))
        self.assertEqual(d3, timedelta(seconds=15))
        self.assertEqual(t.get_sets_count(), 3)
        self.assertEqual(t.get_total_set_time(), timedelta(seconds=80))
        self.assertEqual(t.get_total_rest_time(), timedelta(seconds=60))
        self.assertEqual(summary["total_workout_seconds"], 180)
        self.assertEqual(summary["sets_count"], 3)

    def test_is_workout_and_set_active_flags(self):
        t = WorkoutTimer()
        self.assertFalse(t.is_workout_active())
        t.start_workout(at(0))
        self.assertTrue(t.is_workout_active())
        self.assertFalse(t.is_set_active())
        t.start_set(at(5))
        self.assertTrue(t.is_set_active())
        t.stop_set(at(15))
        self.assertFalse(t.is_set_active())
        t.finish_workout(at(20))
        self.assertFalse(t.is_workout_active())


class TestZeroDuration(unittest.TestCase):
    """2. Нулевая длительность: подход остановлен мгновенно."""

    def test_zero_duration_set_returns_zero(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        t.start_set(at(100))
        duration = t.stop_set(at(100))   # старт == стоп
        self.assertEqual(duration, timedelta(0))
        self.assertEqual(t.get_total_set_time(), timedelta(0))
        self.assertEqual(t.get_sets_count(), 1)  # подход засчитан

    def test_zero_duration_does_not_break_totals(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        t.start_set(at(10))
        t.stop_set(at(10))               # 0 c
        t.start_set(at(20))
        t.stop_set(at(30))               # 10 c
        self.assertEqual(t.get_total_set_time(), timedelta(seconds=10))
        self.assertEqual(t.get_total_rest_time(), timedelta(seconds=10))


class TestNegativeTime(unittest.TestCase):
    """3. Отрицательное время: end < start -> ValueError."""

    def test_stop_set_before_start_raises_value_error(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        t.start_set(at(50))
        with self.assertRaises(ValueError):
            t.stop_set(at(40))           # раньше старта подхода

    def test_invalid_time_error_is_value_error(self):
        self.assertTrue(issubclass(InvalidTimeError, ValueError))

    def test_failed_negative_stop_keeps_state_consistent(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        t.start_set(at(50))
        with self.assertRaises(ValueError):
            t.stop_set(at(40))
        # Подход остался активным, статистика не испорчена.
        self.assertTrue(t.is_set_active())
        self.assertEqual(t.get_sets_count(), 0)
        self.assertEqual(t.get_total_set_time(), timedelta(0))
        # Корректная остановка все еще возможна.
        self.assertEqual(t.stop_set(at(60)), timedelta(seconds=10))

    def test_start_set_before_workout_start_raises(self):
        t = WorkoutTimer()
        t.start_workout(at(100))
        with self.assertRaises(ValueError):
            t.start_set(at(50))

    def test_finish_workout_before_start_raises(self):
        t = WorkoutTimer()
        t.start_workout(at(100))
        with self.assertRaises(ValueError):
            t.finish_workout(at(90))


class TestNoActiveSet(unittest.TestCase):
    """4. Отсутствие активного подхода."""

    def test_stop_without_start_raises(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        with self.assertRaises(NoActiveSetError):
            t.stop_set(at(10))

    def test_double_stop_raises(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        t.start_set(at(10))
        t.stop_set(at(20))
        with self.assertRaises(NoActiveSetError):
            t.stop_set(at(30))

    def test_start_set_without_workout_raises(self):
        t = WorkoutTimer()
        with self.assertRaises(WorkoutNotStartedError):
            t.start_set(at(0))

    def test_double_start_set_raises(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        t.start_set(at(10))
        with self.assertRaises(ValueError):
            t.start_set(at(20))

    def test_operations_on_finished_workout_raise(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        t.finish_workout(at(60))
        with self.assertRaises(WorkoutNotStartedError):
            t.start_set(at(70))
        with self.assertRaises(WorkoutNotStartedError):
            t.finish_workout(at(80))


class TestSetSeries(unittest.TestCase):
    """5. Серия подходов: счетчик и накопление времени."""

    def test_counter_accumulates_over_many_sets(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        for i in range(5):
            base = 10 + i * 60
            t.start_set(at(base))
            t.stop_set(at(base + 20))     # каждый подход 20 c
        self.assertEqual(t.get_sets_count(), 5)
        self.assertEqual(t.get_total_set_time(), timedelta(seconds=100))
        # 4 интервала отдыха по 40 c
        self.assertEqual(t.get_total_rest_time(), timedelta(seconds=160))

    def test_restart_workout_resets_counters(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        t.start_set(at(10))
        t.stop_set(at(30))
        t.finish_workout(at(40))

        # Новая тренировка сбрасывает статистику.
        t.start_workout(at(1000))
        self.assertEqual(t.get_sets_count(), 0)
        self.assertEqual(t.get_total_set_time(), timedelta(0))
        self.assertEqual(t.get_total_rest_time(), timedelta(0))
        t.start_set(at(1010))
        t.stop_set(at(1025))
        self.assertEqual(t.get_sets_count(), 1)
        self.assertEqual(t.get_total_set_time(), timedelta(seconds=15))

    def test_duplicate_start_workout_raises(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        with self.assertRaises(ValueError):
            t.start_workout(at(10))


class TestRestTime(unittest.TestCase):
    """6. Время отдыха: в сессию входит, в время подходов — нет."""

    def test_rest_excluded_from_set_time_included_in_session(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        t.start_set(at(0))
        t.stop_set(at(30))                # подход 30 c
        t.start_set(at(120))              # отдых 90 c
        t.stop_set(at(150))               # подход 30 c
        total_workout = t.get_total_workout_time(at(150))

        self.assertEqual(t.get_total_set_time(), timedelta(seconds=60))
        self.assertEqual(t.get_total_rest_time(), timedelta(seconds=90))
        self.assertEqual(total_workout, timedelta(seconds=150))
        # Инвариант: подходы <= вся сессия (сессия включает отдых и "хвосты").
        self.assertLessEqual(t.get_total_set_time(), total_workout)

    def test_rest_before_first_set_not_counted(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        t.start_set(at(45))               # разминка/настройка — не отдых
        t.stop_set(at(60))
        self.assertEqual(t.get_total_rest_time(), timedelta(0))
        self.assertEqual(t.get_total_set_time(), timedelta(seconds=15))

    def test_zero_rest_between_back_to_back_sets(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        t.start_set(at(10))
        t.stop_set(at(20))
        t.start_set(at(20))               # без отдыха
        t.stop_set(at(30))
        self.assertEqual(t.get_total_rest_time(), timedelta(0))
        self.assertEqual(t.get_total_set_time(), timedelta(seconds=20))

    def test_summary_keys_and_values(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        t.start_set(at(10))
        t.stop_set(at(20))
        t.start_set(at(50))
        t.stop_set(at(70))
        s = t.get_summary(at(70))
        self.assertEqual(
            s,
            {
                "sets_count": 2,
                "total_set_seconds": 30.0,
                "total_rest_seconds": 30.0,
                "total_workout_seconds": 70.0,
            },
        )


class TestFinishWithActiveSet(unittest.TestCase):
    """Дополнительно: завершение тренировки с незавершенным подходом."""

    def test_finish_auto_closes_active_set(self):
        t = WorkoutTimer()
        t.start_workout(at(0))
        t.start_set(at(10))
        summary = t.finish_workout(at(40))  # подход 10->40 закрыт автоматически
        self.assertEqual(summary["sets_count"], 1)
        self.assertEqual(summary["total_set_seconds"], 30.0)
        self.assertFalse(t.is_set_active())


class TestDefaultNowBehaviour(unittest.TestCase):
    """Проверка дефолтного пути (datetime.now()) — исторический баг DI.

    Без явного current_time методы берут системное время; тестируем только
    то, что вызовы не падают и длительность неотрицательна.
    """

    def test_default_current_time_uses_datetime_now(self):
        t = WorkoutTimer()
        t.start_workout()
        t.start_set()
        duration = t.stop_set()
        self.assertGreaterEqual(duration, timedelta(0))
        self.assertEqual(t.get_sets_count(), 1)
        self.assertGreaterEqual(t.get_total_workout_time(), timedelta(0))

    def test_invalid_type_for_current_time_raises(self):
        t = WorkoutTimer()
        with self.assertRaises(ValueError):
            t.start_workout(current_time="2026-12-02")


if __name__ == "__main__":
    unittest.main()
