import pytest
from main import (
    add_contact,
    remove_contact,
    find_by_name,
    find_by_phone_fragment,
    all_sorted,
)


@pytest.fixture
def empty_book():
    return {}


@pytest.fixture
def sample_book():
    return {
        "Ivan": {"phone": "+375291112233", "email": "ivan@example.com"},
        "Petr": {"phone": "+375334445566", "email": "petr@example.com"},
        "Anna": {"phone": "+375447778899", "email": "anna@example.com"},
    }


class TestAddContact:
    def test_add_new_contact(self, empty_book):
        add_contact(empty_book, "Ivan", "+375291112233", "ivan@example.com")
        assert "Ivan" in empty_book
        assert empty_book["Ivan"] == {"phone": "+375291112233", "email": "ivan@example.com"}

    def test_add_duplicate_raises(self, sample_book):
        with pytest.raises(ValueError, match="contact exists"):
            add_contact(sample_book, "Ivan", "+375250000000", "new@example.com")

    def test_book_not_mutated_on_duplicate(self, sample_book):
        original = dict(sample_book)
        with pytest.raises(ValueError):
            add_contact(sample_book, "Ivan", "+375250000000", "new@example.com")
        assert sample_book == original


class TestRemoveContact:
    def test_remove_existing(self, sample_book):
        result = remove_contact(sample_book, "Ivan")
        assert result is True
        assert "Ivan" not in sample_book
        assert len(sample_book) == 2

    def test_remove_nonexistent(self, sample_book):
        result = remove_contact(sample_book, "Unknown")
        assert result is False
        assert len(sample_book) == 3

    def test_remove_from_empty(self, empty_book):
        assert remove_contact(empty_book, "Ivan") is False


class TestFindByName:
    def test_find_existing(self, sample_book):
        result = find_by_name(sample_book, "Petr")
        assert result == {"phone": "+375334445566", "email": "petr@example.com"}

    def test_find_nonexistent(self, sample_book):
        assert find_by_name(sample_book, "Unknown") is None

    def test_find_in_empty(self, empty_book):
        assert find_by_name(empty_book, "Ivan") is None


class TestFindByPhoneFragment:
    def test_find_by_full_number(self, sample_book):
        result = find_by_phone_fragment(sample_book, "+375291112233")
        assert result == ["Ivan"]

    def test_find_by_partial_fragment(self, sample_book):
        result = find_by_phone_fragment(sample_book, "444")
        assert result == ["Petr"]

    def test_find_by_common_fragment(self, sample_book):
        result = find_by_phone_fragment(sample_book, "+375")
        assert result == ["Anna", "Ivan", "Petr"]

    def test_find_no_matches(self, sample_book):
        assert find_by_phone_fragment(sample_book, "999") == []

    def test_find_in_empty_book(self, empty_book):
        assert find_by_phone_fragment(empty_book, "+375") == []

    def test_empty_fragment_matches_all(self, sample_book):
        result = find_by_phone_fragment(sample_book, "")
        assert result == ["Anna", "Ivan", "Petr"]


class TestAllSorted:
    def test_sorted_names(self, sample_book):
        assert all_sorted(sample_book) == ["Anna", "Ivan", "Petr"]

    def test_empty_book(self, empty_book):
        assert all_sorted(empty_book) == []

    def test_single_contact(self):
        book = {"Zebra": {"phone": "+375290000001", "email": "z@z.z"}}
        assert all_sorted(book) == ["Zebra"]