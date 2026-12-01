def parse_slot(slot: str) -> tuple[int, int]:
    if not isinstance(slot, str):
        raise ValueError(f"invalid slot format: {slot}")
    slot = slot.strip()
    parts = slot.split(':')
    if len(parts) != 2:
        raise ValueError(f"invalid slot format: {slot}")
    hours_str, minutes_str = parts
    if not hours_str or not minutes_str:
        raise ValueError(f"invalid slot format: {slot}")
    if ' ' in hours_str or ' ' in minutes_str:
        raise ValueError(f"invalid slot format: {slot}")
    try:
        hours = int(hours_str)
        minutes = int(minutes_str)
    except ValueError:
        raise ValueError(f"invalid slot format: {slot}")
    if not (0 <= hours <= 23 and 0 <= minutes <= 59):
        raise ValueError(f"invalid time values: {slot}")
    return (hours, minutes)


def duration_minutes(start: str, end: str) -> int:
    """Число минут между слотами; end <= start — ValueError."""
    h1, m1 = parse_slot(start)
    h2, m2 = parse_slot(end)
    start_minutes = h1 * 60 + m1
    end_minutes = h2 * 60 + m2
    if end_minutes <= start_minutes:
        raise ValueError(f"end must be after start: {start} -> {end}")
    return end_minutes - start_minutes


def overlaps(a_start: str, a_end: str, b_start: str, b_end: str) -> bool:
    """Пересекаются ли полуинтервалы [a_start, a_end) и [b_start, b_end)."""
    a1, a2 = parse_slot(a_start), parse_slot(a_end)
    b1, b2 = parse_slot(b_start), parse_slot(b_end)
    a_start_min = a1[0] * 60 + a1[1]
    a_end_min = a2[0] * 60 + a2[1]
    b_start_min = b1[0] * 60 + b1[1]
    b_end_min = b2[0] * 60 + b2[1]
    if a_end_min <= a_start_min or b_end_min <= b_start_min:
        raise ValueError("end must be after start")
    return a_start_min < b_end_min and b_start_min < a_end_min