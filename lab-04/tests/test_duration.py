import pytest
from main import duration_minutes


class TestDurationMinutes:
    @pytest.mark.parametrize("start,end,expected", [
        ("09:00", "10:30", 90),
        ("14:00", "15:00", 60),
        ("00:00", "00:01", 1),
        ("00:00", "23:59", 1439),
    ])
    def test_valid_durations(self, start, end, expected):
        assert duration_minutes(start, end) == expected

    @pytest.mark.parametrize("start,end", [
        ("10:00", "10:00"),
        ("15:00", "14:00"),
        ("23:00", "01:00"),
    ])
    def test_invalid_order_raises(self, start, end):
        with pytest.raises(ValueError):
            duration_minutes(start, end)

    def test_invalid_format_raises(self):
        with pytest.raises(ValueError):
            duration_minutes("09:00", "25:00")