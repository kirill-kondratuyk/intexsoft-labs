# Задача 16: Расписание слотов

**Студент:** Кондратюк Кирилл Иванович

## Постановка задачи

Реализуйте:

```python
# main.py
def parse_slot(slot: str) -> tuple[int, int]:
    """'09:30' -> (9, 30); неверный формат — ValueError."""
    ...

def duration_minutes(start: str, end: str) -> int:
    ...

def overlaps(a_start: str, a_end: str, b_start: str, b_end: str) -> bool:
    """Полуинтервалы [start, end)."""
    ...
```

BDD: пересекающиеся и непересекающиеся слоты, `end <= start` — ошибка в `duration_minutes`.

## Структура проекта

```
lab-04/
├── main.py
├── requirements.txt
├── README.md
├── .gitignore
├── tests/
│   ├── __init__.py
│   ├── test_parse_slot.py
│   ├── test_duration.py
│   └── test_overlaps.py
└── features/
    ├── schedule.feature
    └── steps/
        ├── __init__.py
        └── schedule_steps.py
```

## Запуск юнит-тестов

```bash
python -m pip install -r requirements.txt
python -m pytest tests/ -v
```

С измерением покрытия:

```bash
python -m pytest tests/ --cov=main --cov-report=term-missing
```

## Запуск BDD

```bash
python -m pytest features/ -v
```

## Red–Green–Refactor (кратко)

### Функция `parse_slot`

**RED (что падало до реализации).** Написал тест `test_valid_format` для строки `"09:30"` до того, как функция существовала:

```python
def test_valid_format():
    assert parse_slot("09:30") == (9, 30)
```

Результат: `FAILED` — `NameError: name 'parse_slot' is not defined`. Затем добавил тест на невалидные часы `"25:00"` с ожиданием `ValueError` — после минимальной реализации он тоже падал, потому что функция возвращала `(25, 0)` без проверок.

**GREEN (что стало зелёным).** Добавил в `main.py` минимальный код:

```python
def parse_slot(slot: str) -> tuple[int, int]:
    parts = slot.split(':')
    return (int(parts[0]), int(parts[1]))
```

Первый тест прошёл. После этого добавил проверку диапазонов `0 <= hours <= 23` и `0 <= minutes <= 59` — тест на `"25:00"` тоже стал зелёным.

**REFACTOR (что улучшили после).** Обобщил обработку ошибок: добавил проверку длины `parts`, проверку пустых частей (`"09:"`, `":30"`), обернул `int()` в `try/except` для нечисловых символов (`"ab:cd"`). Заменил 9 отдельных тестов на невалидные форматы одним параметризованным:

```python
@pytest.mark.parametrize("bad_slot", [
    "", "0930", "09:30:00", "09:", ":30", "25:00", "09:60", "ab:cd", "09 :30",
])
def test_invalid_formats_raise(self, bad_slot):
    with pytest.raises(ValueError):
        parse_slot(bad_slot)
```

### Функция `overlaps`

**RED (что падало до реализации).** Написал тест на пересечение `overlaps("09:00", "11:00", "10:00", "12:00") is True` — упал с `NameError`. Написал тест на непересечение `overlaps("09:00", "10:00", "11:00", "12:00") is False` — упал, потому что первая заглушка `return True` всегда возвращала `True`.

**GREEN (что стало зелёным).** Реализовал условие пересечения полуинтервалов:

```python
def overlaps(a_start, a_end, b_start, b_end):
    a1, a2 = parse_slot(a_start), parse_slot(a_end)
    b1, b2 = parse_slot(b_start), parse_slot(b_end)
    a_start_min = a1[0] * 60 + a1[1]
    a_end_min = a2[0] * 60 + a2[1]
    b_start_min = b1[0] * 60 + b1[1]
    b_end_min = b2[0] * 60 + b2[1]
    return a_start_min < b_end_min and b_start_min < a_end_min
```

Оба теста прошли.

**REFACTOR (что улучшили после).** Заменил два разрозненных теста одним параметризованным, покрывающим полную таблицу решений — все 8 вариантов расположения интервалов (пересечение слева/справа, вложение одного в другой, касание границ, идентичные интервалы, полная раздельность):

```python
@pytest.mark.parametrize("a_start,a_end,b_start,b_end,expected", [
    ("09:00", "11:00", "10:00", "12:00", True),   # пересечение слева
    ("10:00", "12:00", "09:00", "11:00", True),   # пересечение справа
    ("08:00", "12:00", "09:00", "11:00", True),   # B внутри A
    ("09:00", "11:00", "08:00", "12:00", True),   # A внутри B
    ("09:00", "10:00", "09:00", "10:00", True),   # идентичные
    ("09:00", "10:00", "11:00", "12:00", False),  # A до B
    ("13:00", "14:00", "10:00", "11:00", False),  # A после B
    ("09:00", "10:00", "10:00", "11:00", False),  # касание границ
])
def test_overlap_matrix(self, a_start, a_end, b_start, b_end, expected):
    assert overlaps(a_start, a_end, b_start, b_end) == expected
```

## Итог

- Юнит-тесты: 28 тестов, все зелёные.
- BDD-сценарии: 4 сценария (включая `Структуру сценария` с 3 примерами), все зелёные.
- Покрытие `main.py`: 100%.
- Процесс test-first (red → green → refactor) применён для функций `parse_slot` и `overlaps`.