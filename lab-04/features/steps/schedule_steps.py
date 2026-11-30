from pytest_bdd import given, when, then, parsers
from main import overlaps, duration_minutes


@given(parsers.parse('слот A с "{start}" по "{end}"'))
def slot_a(start, end):
    return {"a_start": start, "a_end": end}


@given(parsers.parse('слот B с "{start}" по "{end}"'))
def slot_b(start, end):
    return {"b_start": start, "b_end": end}


@when("я проверяю пересечение слотов")
def check_overlap(slot_a, slot_b):
    slot_a["overlap"] = overlaps(
        slot_a["a_start"], slot_a["a_end"],
        slot_b["b_start"], slot_b["b_end"]
    )


@then("слоты пересекаются")
def assert_overlap(slot_a):
    assert slot_a["overlap"] is True


@then("слоты не пересекаются")
def assert_no_overlap(slot_a):
    assert slot_a["overlap"] is False


@given(parsers.parse('начальный слот "{start}"'))
def start_slot(start):
    return {"start": start}


@given(parsers.parse('конечный слот "{end}"'))
def end_slot(end):
    return {"end": end}


@when("я вычисляю длительность")
def calc_duration(start_slot, end_slot):
    try:
        start_slot["duration"] = duration_minutes(start_slot["start"], end_slot["end"])
        start_slot["error"] = False
    except ValueError:
        start_slot["error"] = True


@then(parsers.parse("длительность составляет {minutes:d} минут"))
def assert_duration(start_slot, minutes):
    assert start_slot["duration"] == minutes


@then("возникает ошибка")
def assert_error(start_slot):
    assert start_slot["error"] is True