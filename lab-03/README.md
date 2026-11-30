# Задача 16: Телефонная книга

**Студент:** Кондратюк Кирилл Иванович

## Постановка задачи

Напишите тесты и измерьте покрытие для модуля ниже.

```python
from typing import Dict, List, Optional

def add_contact(book: Dict[str, dict], name: str, phone: str, email: str) -> None:
    if name in book:
        raise ValueError("contact exists")
    book[name] = {"phone": phone, "email": email}

def remove_contact(book: Dict[str, dict], name: str) -> bool:
    if name in book:
        del book[name]
        return True
    return False

def find_by_name(book: Dict[str, dict], name: str) -> Optional[dict]:
    return book.get(name)

def find_by_phone_fragment(book: Dict[str, dict], fragment: str) -> List[str]:
    return sorted(n for n, c in book.items() if fragment in c["phone"])

def all_sorted(book: Dict[str, dict]) -> List[str]:
    return sorted(book.keys())