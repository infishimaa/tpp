package ua.ki241.rgr;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class MokRepository {

    private final JdbcTemplate jdbcTemplate;

    public MokRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> findAllOlympics() {
        return jdbcTemplate.queryForList("""
                SELECT id, name, year, host_city
                FROM olympics
                ORDER BY id
                """);
    }

    public List<Map<String, Object>> findAllSports() {
        return jdbcTemplate.queryForList("""
                SELECT id, name, olympics_id
                FROM sports
                ORDER BY id
                """);
    }

    public List<Map<String, Object>> findAllAthletes() {
        return jdbcTemplate.queryForList("""
                SELECT id, full_name, country, sport_id
                FROM athletes
                ORDER BY id
                """);
    }

        public Map<String, Object> findOlympicsById(long id) {
        return jdbcTemplate.queryForMap("""
                SELECT id, name, year, host_city
                FROM olympics
                WHERE id = ?
                """, id);
    }

    public Map<String, Object> createOlympics(OlympicsRequest request) {
        return jdbcTemplate.queryForMap("""
                INSERT INTO olympics (name, year, host_city)
                VALUES (?, ?, ?)
                RETURNING id, name, year, host_city
                """,
                request.name(), request.year(), request.host_city());
    }

    public Map<String, Object> updateOlympics(
            long id, OlympicsRequest request) {

        return jdbcTemplate.queryForMap("""
                UPDATE olympics
                SET name = ?, year = ?, host_city = ?
                WHERE id = ?
                RETURNING id, name, year, host_city
                """,
                request.name(), request.year(), request.host_city(), id);
    }

    public int deleteOlympics(long id) {
        return jdbcTemplate.update(
                "DELETE FROM olympics WHERE id = ?", id);
    }

        public Map<String, Object> findSportById(long id) {
        return jdbcTemplate.queryForMap("""
                SELECT id, name, olympics_id
                FROM sports
                WHERE id = ?
                """, id);
    }

    public Map<String, Object> createSport(SportRequest request) {
        return jdbcTemplate.queryForMap("""
                INSERT INTO sports (name, olympics_id)
                VALUES (?, ?)
                RETURNING id, name, olympics_id
                """,
                request.name(), request.olympics_id());
    }

    public Map<String, Object> updateSport(long id, SportRequest request) {
        return jdbcTemplate.queryForMap("""
                UPDATE sports
                SET name = ?, olympics_id = ?
                WHERE id = ?
                RETURNING id, name, olympics_id
                """,
                request.name(), request.olympics_id(), id);
    }

    public int deleteSport(long id) {
        return jdbcTemplate.update(
                "DELETE FROM sports WHERE id = ?", id);
    }

        public Map<String, Object> findAthleteById(long id) {
        return jdbcTemplate.queryForMap("""
                SELECT id, full_name, country, sport_id
                FROM athletes
                WHERE id = ?
                """, id);
    }

    public Map<String, Object> createAthlete(AthleteRequest request) {
        return jdbcTemplate.queryForMap("""
                INSERT INTO athletes (full_name, country, sport_id)
                VALUES (?, ?, ?)
                RETURNING id, full_name, country, sport_id
                """,
                request.full_name(), request.country(), request.sport_id());
    }

    public Map<String, Object> updateAthlete(
            long id, AthleteRequest request) {

        return jdbcTemplate.queryForMap("""
                UPDATE athletes
                SET full_name = ?, country = ?, sport_id = ?
                WHERE id = ?
                RETURNING id, full_name, country, sport_id
                """,
                request.full_name(), request.country(), request.sport_id(), id);
    }

    public int deleteAthlete(long id) {
        return jdbcTemplate.update(
                "DELETE FROM athletes WHERE id = ?", id);
    }

}