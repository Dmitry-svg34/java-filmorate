package ru.yandex.practicum.filmorate;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Mpa;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.film.FilmDbStorage;
import ru.yandex.practicum.filmorate.storage.genre.GenreDbStorage;
import ru.yandex.practicum.filmorate.storage.mpa.MpaDbStorage;
import ru.yandex.practicum.filmorate.storage.user.UserDbStorage;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@AutoConfigureTestDatabase
@Import({UserDbStorage.class, FilmDbStorage.class, MpaDbStorage.class, GenreDbStorage.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class FilmoRateApplicationTests {
	private final UserDbStorage userStorage;
	private final FilmDbStorage filmStorage;
	private final MpaDbStorage mpaStorage;
	private final GenreDbStorage genreStorage;

	@Test
	void testCreateAndFindUser() {
		User newUser = new User();
		newUser.setEmail("test@mail.ru");
		newUser.setLogin("testLogin");
		newUser.setName("Test Name");
		newUser.setBirthday(LocalDate.of(1995, 5, 15));

		User created = userStorage.create(newUser);
		Optional<User> found = userStorage.findById(created.getId());

		assertThat(found)
				.isPresent()
				.hasValueSatisfying(u -> assertThat(u.getEmail()).isEqualTo("test@mail.ru"));
	}

	@Test
	void testCreateAndFindFilmWithMpaAndGenres() {
		LinkedHashSet<Genre> genres = new LinkedHashSet<>();
		genres.add(new Genre(1, null));

		Film newFilm = Film.builder()
				.name("Test Film")
				.description("Description")
				.releaseDate(LocalDate.of(2020, 1, 1))
				.duration(120)
				.mpa(new Mpa(1, null))
				.genres(genres)
				.build();

		Film created = filmStorage.create(newFilm);
		Optional<Film> found = filmStorage.findById(created.getId());

		assertThat(found).isPresent();
		assertThat(found.get().getMpa().getName()).isEqualTo("G");
		assertThat(found.get().getGenres()).hasSize(1);
	}

	@Test
	void testFindAllMpaAndGenres() {
		List<Mpa> mpaList = mpaStorage.findAll();
		List<Genre> genreList = genreStorage.findAll();

		assertThat(mpaList).hasSize(5);
		assertThat(genreList).hasSize(6);
	}
}
