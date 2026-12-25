package ru.orm.platform.web;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import ru.orm.platform.service.PlatformException;

import java.util.Locale;
import java.util.Map;

@RestControllerAdvice
@RequiredArgsConstructor
public class ApiErrors {
    private final MessageSource messages;

    @ExceptionHandler(PlatformException.class)
    public ProblemDetail businessError(PlatformException error) {
        HttpStatus status = switch (error.kind()) {
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case INVALID -> HttpStatus.BAD_REQUEST;
            case CONFLICT -> HttpStatus.CONFLICT;
        };
        return problem(status, error.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail invalidFields(MethodArgumentNotValidException error) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Проверьте поля запроса");
        problem.setProperty("errors", error.getBindingResult().getFieldErrors().stream()
                .map(this::fieldError).toList());
        return problem;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ProblemDetail invalidRequest() {
        return problem(HttpStatus.BAD_REQUEST, "Проверьте формат и обязательные параметры запроса");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail constraintViolation() {
        return problem(HttpStatus.CONFLICT, "Операция нарушает уникальность или ограничения связей");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ProblemDetail resourceMissing() {
        return problem(HttpStatus.NOT_FOUND, "Запрошенный ресурс не найден");
    }

    private static ProblemDetail problem(HttpStatus status, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(switch (status) {
            case NOT_FOUND -> "Ресурс не найден";
            case CONFLICT -> "Конфликт данных";
            default -> "Ошибка запроса";
        });
        return problem;
    }

    private Map<String, String> fieldError(FieldError error) {
        String message = messages.getMessage(error.getCode(), error.getArguments(),
                "Некорректное значение", Locale.forLanguageTag("ru"));
        return Map.of("field", error.getField(), "message", message);
    }
}
