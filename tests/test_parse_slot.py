import pytest
from main import parse_slot


class TestParseSlot:
    @pytest.mark.parametrize("slot,expected", [
        ("09:30", (9, 30)),
        ("00:00", (0, 0)),
        ("23:59", (23, 59)),
        ("9:30",  (9, 30)),
        ("09:5",  (9, 5)),
    ])
    def test_valid_formats(self, slot, expected):
        assert parse_slot(slot) == expected

    @pytest.mark.parametrize("bad_slot", [
        "",
        "0930",
        "09:30:00",
        "09:",
        ":30",
        "25:00",
        "09:60",
        "-1:00",
        "ab:cd",
        "09 :30",
    ])
    def test_invalid_formats_raise(self, bad_slot):
        with pytest.raises(ValueError):
            parse_slot(bad_slot)

    @pytest.mark.parametrize("slot", [
        " 09:30",
        "09:30 ",
    ])
    def test_valid_with_spaces(self, slot):
        assert parse_slot(slot) == (9, 30)