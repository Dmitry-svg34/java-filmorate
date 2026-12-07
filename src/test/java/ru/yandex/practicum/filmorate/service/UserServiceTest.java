package ru.yandex.practicum.filmorate.service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;
// Раскомментируйте при необходимости, если UserService принимает хранилище в конструктор:
// import ru.yandex.practicum.filmorate.storage.user.InMemoryUserStorage;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    private UserService userService;
    private Validator validator;

    @BeforeEach
    void setUp() {
        // Если у вас конструктор без параметров:
        userService = new UserService();
        // Если UserService принимает UserStorage, замените строку выше на:
        // userService = new UserService(new InMemoryUserStorage());

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testValidUser() {
        User user = createBaseValidUser();
        User created = userService.create(user);

        assertNotNull(created.getId());
        assertEquals("validLogin", created.getLogin());
        assertEquals("Valid Name", created.getName());
    }

    @Test
    void testNullNameUsesLogin() {
        User user = createBaseValidUser();
        user.setName(null);

        User created = userService.create(user);

        assertEquals("validLogin", created.getName());
    }

    @Test
    void testEmptyLogin() {
        User user = createBaseValidUser();
        user.setLogin("");

        Set<ConstraintViolation<User>> violations = validator.validate(user);
        assertFalse(violations.isEmpty(), "Пустой логин должен вызывать ошибку валидации");
    }

    @Test
    void testLoginWithSpaces() {
        User user = createBaseValidUser();
        user.setLogin("login with spaces");

        Set<ConstraintViolation<User>> violations = validator.validate(user);
        assertFalse(violations.isEmpty(), "Логин с пробелами должен вызывать ошибку валидации");
    }

    @Test
    void testInvalidEmail() {
        User user = createBaseValidUser();
        user.setEmail("invalid-email.ru");

        Set<ConstraintViolation<User>> violations = validator.validate(user);
        assertFalse(violations.isEmpty(), "Некорректный email должен вызывать ошибку валидации");
    }

    @Test
    void testFutureBirthday() {
        User user = createBaseValidUser();
        user.setBirthday(LocalDate.now().plusDays(1));

        assertThrows(ValidationException.class, () -> userService.create(user));
    }

    private User createBaseValidUser() {
        User user = new User();
        user.setEmail("user@example.com");
        user.setLogin("validLogin");
        user.setName("Valid Name");
        user.setBirthday(LocalDate.of(1995, 5, 15));
        return user;
    }
}
