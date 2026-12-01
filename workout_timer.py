"""workout_timer.py — Таймер подхода в тренировке (Вариант 16).

Модуль учитывает:
    * время начала/окончания тренировки;
    * длительность каждого подхода (set);
    * время отдыха (rest) между подходами;
    * суммарное время тренировки и суммарное время подходов.

Ключевой проектном решении для тестируемости: все методы, которым нужно
"текущее время", принимают параметр ``current_time`` (dependency injection).
Если он не передан — по умолчанию используется ``datetime.now()``.

История (для отчета по AI-рефлексии):
    Базовая версия, сгенерированная ИИ, использовала ``datetime.now()`` /
    ``time.time()`` напрямую внутри методов. Это делало тесты "плавающими"
    (flaky), поэтому был добавлен параметр ``current_time``.
"""

from __future__ import annotations

from datetime import datetime, timedelta


class WorkoutTimerError(Exception):
    """Базовое исключение модуля workout_timer."""


class NoActiveSetError(WorkoutTimerError):
    """Подход не был начат (или уже остановлен), но попытка его остановить."""


class WorkoutNotStartedError(WorkoutTimerError):
    """Тренировка еще не начата, либо уже завершена."""


class InvalidTimeError(WorkoutTimerError, ValueError):
    """Некорректные временные параметры (например, end < start).

    Наследуется от ValueError, чтобы соответствовать требованию задания:
    "должно выбрасываться исключение ValueError".
    """


def _resolve_time(current_time=None) -> datetime:
    """Вернуть переданное время или ``datetime.now()``.

    :param current_time: явная метка времени (для DI в тестах). Если None —
        берётся системное время (исторически — баг, оставлен как дефолт API).
    :raises InvalidTimeError: если передан объект неверного типа.
    """
    if current_time is None:
        return datetime.now()
    if not isinstance(current_time, datetime):
        raise InvalidTimeError(
            f"current_time должен быть datetime, получено: {type(current_time).__name__}"
        )
    return current_time


class WorkoutTimer:
    """Таймер тренировки: подходы, отдых, суммарное время."""

    def __init__(self) -> None:
        self._started_at: datetime | None = None
        self._finished_at: datetime | None = None

        # Активный подход
        self._set_started_at: datetime | None = None

        # Накопленная статистика
        self._sets_count: int = 0
        self._total_set_time: timedelta = timedelta(0)
        self._total_rest_time: timedelta = timedelta(0)
        self._last_set_finished_at: datetime | None = None

    # ------------------------------------------------------------------ #
    # Тренировка
    # ------------------------------------------------------------------ #
    def start_workout(self, current_time=None) -> datetime:
        """Начать тренировку. Возвращает метку начала.

        :raises InvalidTimeError: повторный вызов без завершения тренировки.
        """
        if self._started_at is not None and self._finished_at is None:
            raise InvalidTimeError("Тренировка уже начата")
        now = _resolve_time(current_time)
        self._started_at = now
        self._finished_at = None
        self._set_started_at = None
        self._sets_count = 0
        self._total_set_time = timedelta(0)
        self._total_rest_time = timedelta(0)
        self._last_set_finished_at = None
        return now

    def finish_workout(self, current_time=None) -> dict:
        """Завершить тренировку и вернуть итоговую статистику.

        :raises WorkoutNotStartedError: тренировка не начата или уже завершена.
        :raises InvalidTimeError: время завершения раньше начала.
        """
        if self._started_at is None or self._finished_at is not None:
            raise WorkoutNotStartedError("Тренировка не начата или уже завершена")
        if self._set_started_at is not None:
            # Активный подход на момент завершения — считаем его оконченным сейчас.
            self.stop_set(current_time)
        now = _resolve_time(current_time)
        if now < self._started_at:
            raise InvalidTimeError("Время завершения раньше начала тренировки")
        self._finished_at = now
        return self.get_summary(now)

    def is_workout_active(self) -> bool:
        return self._started_at is not None and self._finished_at is None

    # ------------------------------------------------------------------ #
    # Подходы
    # ------------------------------------------------------------------ #
    def start_set(self, current_time=None) -> datetime:
        """Начать подход.

        Всё время с момента окончания предыдущего подхода до начала текущего
        автоматически засчитывается как отдых.

        :raises WorkoutNotStartedError: тренировка не начата.
        :raises InvalidTimeError: подход уже активен или время раньше текущей метки.
        """
        if not self.is_workout_active():
            raise WorkoutNotStartedError("Нельзя начать подход: тренировка не начата")
        if self._set_started_at is not None:
            raise InvalidTimeError("Подход уже начат — сначала остановите его")
        now = _resolve_time(current_time)
        if now < self._started_at:
            raise InvalidTimeError("Время старта подхода раньше начала тренировки")
        # Учет отдыха между подходами.
        if self._last_set_finished_at is not None:
            rest = now - self._last_set_finished_at
            if rest < timedelta(0):
                raise InvalidTimeError("Отрицательное время отдыха")
            self._total_rest_time += rest
        self._set_started_at = now
        return now

    def stop_set(self, current_time=None) -> timedelta:
        """Остановить активный подход, вернуть его длительность.

        :raises NoActiveSetError: активного подхода нет.
        :raises InvalidTimeError: время остановки раньше времени старта.
        """
        if self._set_started_at is None:
            raise NoActiveSetError("Нет активного подхода — останавливать нечего")
        now = _resolve_time(current_time)
        duration = now - self._set_started_at
        if duration < timedelta(0):
            raise InvalidTimeError(
                "Время окончания подхода меньше времени начала"
            )
        self._total_set_time += duration
        self._sets_count += 1
        self._last_set_finished_at = now
        self._set_started_at = None
        return duration

    def is_set_active(self) -> bool:
        return self._set_started_at is not None

    # ------------------------------------------------------------------ #
    # Статистика
    # ------------------------------------------------------------------ #
    def get_sets_count(self) -> int:
        """Количество завершенных подходов."""
        return self._sets_count

    def get_total_set_time(self) -> timedelta:
        """Суммарное время только подходов (без отдыха)."""
        return self._total_set_time

    def get_total_rest_time(self) -> timedelta:
        """Суммарное время отдыха между подходами."""
        return self._total_rest_time

    def get_total_workout_time(self, current_time=None) -> timedelta:
        """Суммарное время тренировки.

        Для завершенной тренировки — finished_at - started_at.
        Для активной — current_time - started_at.

        :raises WorkoutNotStartedError: тренировка не начата.
        """
        if self._started_at is None:
            raise WorkoutNotStartedError("Тренировка не начата")
        end = self._finished_at if self._finished_at is not None else _resolve_time(current_time)
        total = end - self._started_at
        if total < timedelta(0):
            raise InvalidTimeError("Отрицательная длительность тренировки")
        return total

    def get_summary(self, current_time=None) -> dict:
        """Итоговая сводка тренировки (в секундах — удобно для проверок)."""
        total = self.get_total_workout_time(current_time)
        return {
            "sets_count": self._sets_count,
            "total_set_seconds": self._total_set_time.total_seconds(),
            "total_rest_seconds": self._total_rest_time.total_seconds(),
            "total_workout_seconds": total.total_seconds(),
        }
