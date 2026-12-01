package by.bsuir.phonebook.oop;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

/**
 * ООП-подход: сервисный класс с инкапсулированным приватным состоянием
 * (репозиторий, паттерн валидации) и методами экземпляра.
 * Вся бизнес-логика, включая проверку белорусских номеров, скрыта внутри класса —
 * контроллер не знает ни о регулярных выражениях, ни о способе хранения.
 */
@Service
public class ContactService {

    private final ContactRepository repository;
    private final Pattern belarusPhonePattern;

    public ContactService(ContactRepository repository) {
        this.repository = repository;
        this.belarusPhonePattern = Pattern.compile("^\\+375\\d{9}$");
    }

    /** Добавляет контакт; бросает InvalidPhoneException при неверном формате телефона. */
    @Transactional
    public Contact addContact(String name, String surname, String patronymic, String phone) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Field 'name' must not be blank");
        }
        validatePhone(phone);
        Contact contact = new Contact(
                name.trim(),
                surname == null ? "" : surname.trim(),
                patronymic == null ? "" : patronymic.trim(),
                phone.trim());
        return repository.save(contact);
    }

    /** Удаляет контакт по id. Возвращает false, если контакт не найден. */
    @Transactional
    public boolean deleteContact(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }

    @Transactional(readOnly = true)
    public List<Contact> findByName(String name) {
        return repository.findByNameContainingIgnoreCaseOrderByNameAsc(name.trim());
    }

    @Transactional(readOnly = true)
    public List<Contact> findByPhoneFragment(String fragment) {
        return repository.findByPhoneContainsOrderByNameAsc(fragment.trim());
    }

    /** Список всех контактов, отсортированный по алфавиту (фамилия, затем имя). */
    @Transactional(readOnly = true)
    public List<Contact> listSorted() {
        return repository.findAllByOrderBySurnameAscNameAsc();
    }

    /** Инкапсулированная проверка: телефон строго в формате +375XXXXXXXXX. */
    private void validatePhone(String phone) {
        if (phone == null || !belarusPhonePattern.matcher(phone).matches()) {
            throw new InvalidPhoneException(phone);
        }
    }
}