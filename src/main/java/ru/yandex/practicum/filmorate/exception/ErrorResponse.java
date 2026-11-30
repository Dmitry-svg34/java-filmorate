package ru.yandex.practicum.filmorate.exception;

public record ErrorResponse(String error, String message, int status, long timestamp) {
}

