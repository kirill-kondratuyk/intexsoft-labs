package by.bsuir.phonebook.structural;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Структурный (процедурный) стиль реализации телефонной книги.
 * Здесь нет ООП-абстракций с инкапсуляцией: только набор статических функций,
 * которые принимают простые данные (строки, Map) и работают с PostgreSQL
 * напрямую через JdbcTemplate. Логика валидации, поиска и сортировки
 * вынесена в отдельные функции.
 */
public final class StructuralPhoneBookService {

    /** Белорусский формат: "+375" и ровно 9 цифр после кода страны (всего 12 символов). */
    private static final Pattern BELARUS_PHONE_PATTERN = Pattern.compile("^\\+375\\d{9}$");

    private StructuralPhoneBookService() {
        // класс-набор функций, экземпляров не бывает
    }

    /* ------------------------- Валидация ------------------------- */

    /** Проверяет, что телефон задан в белорусском формате +375XXXXXXXXX. */
    public static boolean isValidBelarusPhone(String phone) {
        return phone != null && BELARUS_PHONE_PATTERN.matcher(phone).matches();
    }

    /** Возвращает текст ошибки или null, если данных достаточно. */
    public static String validateContactForm(String name, String surname, String patronymic, String phone) {
        if (isBlank(name)) {
            return "Field 'name' must not be blank";
        }
        if (!isValidBelarusPhone(phone)) {
            return "Phone must match Belarusian format +375XXXXXXXXX (12 digits total)";
        }
        return null;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /* ---------------------- Операции над БД ---------------------- */

    /** Добавляет контакт. Возвращает id новой записи. Бросает IllegalArgumentException при неверном телефоне. */
    public static long addContact(JdbcTemplate jdbc, String name, String surname,
                                  String patronymic, String phone) {
        String error = validateContactForm(name, surname, patronymic, phone);
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        Long id = jdbc.queryForObject(
                "INSERT INTO structural_contacts (name, surname, patronymic, phone) "
                        + "VALUES (?, ?, ?, ?) RETURNING id",
                Long.class, name.trim(), trimOrEmpty(surname), trimOrEmpty(patronymic), phone.trim());
        return id == null ? 0L : id;
    }

    /** Удаляет контакт по id. Возвращает true, если запись существовала. */
    public static boolean deleteContact(JdbcTemplate jdbc, long id) {
        return jdbc.update("DELETE FROM structural_contacts WHERE id = ?", id) > 0;
    }

    /** Поиск по имени (регистронезависимое вхождение подстроки), результат отсортирован по алфавиту. */
    public static List<Map<String, Object>> findByName(JdbcTemplate jdbc, String name) {
        return jdbc.queryForList(
                "SELECT id, name, surname, patronymic, phone FROM structural_contacts "
                        + "WHERE LOWER(name) LIKE LOWER(?) ORDER BY name ASC",
                "%" + name.trim() + "%");
    }

    /** Поиск по фрагменту телефона (например, "2912345"). */
    public static List<Map<String, Object>> findByPhoneFragment(JdbcTemplate jdbc, String fragment) {
        return jdbc.queryForList(
                "SELECT id, name, surname, patronymic, phone FROM structural_contacts "
                        + "WHERE REPLACE(REPLACE(REPLACE(phone, '-', ''), ' ', ''), '(', '') LIKE ? "
                        + "ORDER BY name ASC",
                "%" + fragment.trim() + "%");
    }

    /** Весь список контактов, отсортированный по алфавиту. */
    public static List<Map<String, Object>> listAllSortedByName(JdbcTemplate jdbc) {
        return jdbc.queryForList(
                "SELECT id, name, surname, patronymic, phone FROM structural_contacts ORDER BY name ASC");
    }

    /** Одна запись по id либо null. */
    public static Map<String, Object> findById(JdbcTemplate jdbc, long id) {
        try {
            return jdbc.queryForMap(
                    "SELECT id, name, surname, patronymic, phone FROM structural_contacts WHERE id = ?", id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    /* --------------------------- Утилиты -------------------------- */

    private static String trimOrEmpty(String s) {
        return s == null ? "" : s.trim();
    }

    /** Приводит строку из запроса к упорядоченному JSON-совместимому виду. */
    public static Map<String, Object> toResponseRow(Map<String, Object> row) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", row.get("id"));
        result.put("name", row.get("name"));
        result.put("surname", row.get("surname"));
        result.put("patronymic", row.get("patronymic"));
        result.put("phone", row.get("phone"));
        return result;
    }
}
