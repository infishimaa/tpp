package ua.ki241.rgr;

import java.net.URI;

import jakarta.validation.Valid;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api")
public class MokApiController {

    private final MokRepository repository;

    public MokApiController(MokRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/olympics")
    public List<Map<String, Object>> getOlympics() {
        log.info("Reading olympics");
        return repository.findAllOlympics();
    }

    @GetMapping("/sports")
    public List<Map<String, Object>> getSports() {
        log.info("Reading sports");
        return repository.findAllSports();
    }

    @GetMapping("/athletes")
    public List<Map<String, Object>> getAthletes() {
        log.info("Reading athletes");
        return repository.findAllAthletes();
    }

        @GetMapping("/olympics/{id}")
    public Map<String, Object> getOlympicsById(@PathVariable long id) {
        return repository.findOlympicsById(id);
    }

    @PostMapping("/olympics")
    public ResponseEntity<Map<String, Object>> createOlympics(
            @Valid @RequestBody OlympicsRequest request) {

        Map<String, Object> created = repository.createOlympics(request);

        log.info("Created olympics with id {}", created.get("id"));

        return ResponseEntity
                .created(URI.create("/api/olympics/" + created.get("id")))
                .body(created);
    }

    @PutMapping("/olympics/{id}")
    public Map<String, Object> updateOlympics(
            @PathVariable long id,
            @Valid @RequestBody OlympicsRequest request) {

        Map<String, Object> updated =
                repository.updateOlympics(id, request);

        log.info("Updated olympics with id {}", id);
        return updated;
    }

    @DeleteMapping("/olympics/{id}")
    public ResponseEntity<Void> deleteOlympics(@PathVariable long id) {
        if (repository.deleteOlympics(id) == 0) {
            throw new EmptyResultDataAccessException(1);
        }

        log.info("Deleted olympics with id {}", id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(EmptyResultDataAccessException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(
            EmptyResultDataAccessException exception) {

        return ResponseEntity.status(404)
                .body(Map.of("error", "Запис не знайдено"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleConflict(
            DataIntegrityViolationException exception) {

        return ResponseEntity.status(409)
                .body(Map.of(
                        "error",
                        "Операція порушує обмеження даних. "
                                + "Перевірте пов’язані записи."));
    }

        @GetMapping("/csrf")
    public Map<String, String> getCsrf(CsrfToken csrfToken) {
        return Map.of(
                "headerName", csrfToken.getHeaderName(),
                "token", csrfToken.getToken());
    }

        @GetMapping("/sports/{id}")
    public Map<String, Object> getSportById(@PathVariable long id) {
        return repository.findSportById(id);
    }

    @PostMapping("/sports")
    public ResponseEntity<Map<String, Object>> createSport(
            @Valid @RequestBody SportRequest request) {

        Map<String, Object> created = repository.createSport(request);

        log.info("Created sport with id {}", created.get("id"));

        return ResponseEntity
                .created(URI.create("/api/sports/" + created.get("id")))
                .body(created);
    }

    @PutMapping("/sports/{id}")
    public Map<String, Object> updateSport(
            @PathVariable long id,
            @Valid @RequestBody SportRequest request) {

        Map<String, Object> updated = repository.updateSport(id, request);

        log.info("Updated sport with id {}", id);
        return updated;
    }

    @DeleteMapping("/sports/{id}")
    public ResponseEntity<Void> deleteSport(@PathVariable long id) {
        if (repository.deleteSport(id) == 0) {
            throw new EmptyResultDataAccessException(1);
        }

        log.info("Deleted sport with id {}", id);
        return ResponseEntity.noContent().build();
    }

        @GetMapping("/athletes/{id}")
    public Map<String, Object> getAthleteById(@PathVariable long id) {
        return repository.findAthleteById(id);
    }

    @PostMapping("/athletes")
    public ResponseEntity<Map<String, Object>> createAthlete(
            @Valid @RequestBody AthleteRequest request) {

        Map<String, Object> created = repository.createAthlete(request);

        log.info("Created athlete with id {}", created.get("id"));

        return ResponseEntity
                .created(URI.create("/api/athletes/" + created.get("id")))
                .body(created);
    }

    @PutMapping("/athletes/{id}")
    public Map<String, Object> updateAthlete(
            @PathVariable long id,
            @Valid @RequestBody AthleteRequest request) {

        Map<String, Object> updated =
                repository.updateAthlete(id, request);

        log.info("Updated athlete with id {}", id);
        return updated;
    }

    @DeleteMapping("/athletes/{id}")
    public ResponseEntity<Void> deleteAthlete(@PathVariable long id) {
        if (repository.deleteAthlete(id) == 0) {
            throw new EmptyResultDataAccessException(1);
        }

        log.info("Deleted athlete with id {}", id);
        return ResponseEntity.noContent().build();
    }

}