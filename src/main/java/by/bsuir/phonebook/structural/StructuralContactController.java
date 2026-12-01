package by.bsuir.phonebook.structural;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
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
import java.util.stream.Collectors;

/**
 * REST-контроллер структурного подхода. Тонкая обёртка: сам он только разбирает
 * HTTP-запрос и вызывает статические функции StructuralPhoneBookService.
 */
@RestController
@RequestMapping("/api/structural/contacts")
public class StructuralContactController {

    private final JdbcTemplate jdbc;

    public StructuralContactController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** POST /api/structural/contacts — добавить контакт (валидация телефона). */
    @PostMapping
    public ResponseEntity<Map<String, Object>> add(@RequestBody Map<String, String> body) {
        try {
            long id = StructuralPhoneBookService.addContact(
                    jdbc, body.get("name"), body.get("surname"),
                    body.get("patronymic"), body.get("phone"));
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("id", id);
            response.put("message", "Contact added");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        }
    }

    /** DELETE /api/structural/contacts/{id} — удалить контакт. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable("id") long id) {
        boolean removed = StructuralPhoneBookService.deleteContact(jdbc, id);
        if (!removed) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(errorBody("Contact with id " + id + " not found"));
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Contact deleted");
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/structural/contacts — список по алфавиту;
     * ?name=... — поиск по имени; ?phoneFragment=... — поиск по фрагменту телефона.
     */
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> list(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "phoneFragment", required = false) String phoneFragment) {

        List<Map<String, Object>> rows;
        if (name != null && !name.isBlank()) {
            rows = StructuralPhoneBookService.findByName(jdbc, name);
        } else if (phoneFragment != null && !phoneFragment.isBlank()) {
            rows = StructuralPhoneBookService.findByPhoneFragment(jdbc, phoneFragment);
        } else {
            rows = StructuralPhoneBookService.listAllSortedByName(jdbc);
        }
        List<Map<String, Object>> body = rows.stream()
                .map(StructuralPhoneBookService::toResponseRow)
                .collect(Collectors.toList());
        return ResponseEntity.ok(body);
    }

    private static ResponseEntity<Map<String, Object>> badRequest(String message) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorBody(message));
    }

    private static Map<String, Object> errorBody(String message) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("error", message);
        return error;
    }
}
