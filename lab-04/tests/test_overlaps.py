import pytest
from main import overlaps


class TestOverlaps:
    @pytest.mark.parametrize("a_start,a_end,b_start,b_end,expected", [
        ("09:00", "11:00", "10:00", "12:00", True),
        ("10:00", "12:00", "09:00", "11:00", True),
        ("08:00", "12:00", "09:00", "11:00", True),
        ("09:00", "11:00", "08:00", "12:00", True),
        ("09:00", "10:00", "09:00", "10:00", True),
        ("09:00", "10:00", "11:00", "12:00", False),
        ("13:00", "14:00", "10:00", "11:00", False),
        ("09:00", "10:00", "10:00", "11:00", False),
    ])
    def test_overlap_matrix(self, a_start, a_end, b_start, b_end, expected):
        assert overlaps(a_start, a_end, b_start, b_end) == expected

    def test_invalid_slot_raises(self):
        with pytest.raises(ValueError):
            overlaps("09:00", "10:00", "10:00", "09:00")

    def test_invalid_format_raises(self):
        with pytest.raises(ValueError):
            overlaps("09:00", "10:00", "25:00", "26:00")