package by.bsuir.phonebook.oop;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ООП-подход: REST-контроллер, делегирующий всю работу сервису ContactService.
 * Базовый URL: /api/oop/contacts
 */
@RestController
@RequestMapping("/api/oop/contacts")
public class OopContactController {

    private final ContactService contactService;

    public OopContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    /** POST /api/oop/contacts — добавить контакт (валидация телефона внутри сервиса). */
    @PostMapping
    public ResponseEntity<Map<String, Object>> add(@RequestBody Map<String, String> body) {
        Contact saved = contactService.addContact(
                body.get("name"), body.get("surname"),
                body.get("patronymic"), body.get("phone"));
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", saved.getId());
        response.put("message", "Contact added");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** DELETE /api/oop/contacts/{id} — удалить контакт. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable("id") Long id) {
        boolean removed = contactService.deleteContact(id);
        if (!removed) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Contact with id " + id + " not found"));
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Contact deleted");
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/oop/contacts — список по алфавиту;
     * ?name=... — поиск по имени; ?phoneFragment=... — поиск по фрагменту телефона.
     */
    @GetMapping
    public ResponseEntity<List<Contact>> list(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "phoneFragment", required = false) String phoneFragment) {

        if (name != null && !name.isBlank()) {
            return ResponseEntity.ok(contactService.findByName(name));
        }
        if (phoneFragment != null && !phoneFragment.isBlank()) {
            return ResponseEntity.ok(contactService.findByPhoneFragment(phoneFragment));
        }
        return ResponseEntity.ok(contactService.listSorted());
    }

    /* --------- Обработка ошибок, инкапсулированных в сервисе --------- */

    @ExceptionHandler(InvalidPhoneException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidPhone(InvalidPhoneException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error(e.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error(e.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicate(DataIntegrityViolationException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error("Contact violates constraints (duplicate phone?)"));
    }

    private static Map<String, Object> error(String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", message);
        return body;
    }
}