package ru.yandex.practicum.filmorate.storage.mpa;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Mpa;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class MpaDbStorage {
    private final JdbcTemplate jdbcTemplate;

    public List<Mpa> findAll() {
        String sql = "SELECT id, name FROM mpa ORDER BY id ASC";
        return jdbcTemplate.query(sql, this::mapRowToMpa);
    }

    public Mpa findById(int id) {
        String sql = "SELECT id, name FROM mpa WHERE id = ?";
        List<Mpa> results = jdbcTemplate.query(sql, this::mapRowToMpa, id);
        if (results.isEmpty()) {
            throw new NotFoundException("Рейтинг MPA с id=" + id + " не найден");
        }
        return results.get(0);
    }

    private Mpa mapRowToMpa(ResultSet rs, int rowNum) throws SQLException {
        return new Mpa(rs.getInt("id"), rs.getString("name"));
    }
}
