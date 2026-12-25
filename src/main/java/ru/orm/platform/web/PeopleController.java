package ru.orm.platform.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.orm.platform.dto.CatalogData.*;
import ru.orm.platform.service.PeopleService;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PeopleController {
    private final PeopleService people;

    @GetMapping("/users")
    public List<UserView> list() {
        return people.listUsers();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserView create(@Valid @RequestBody UserInput input) {
        return people.createUser(input);
    }

    @GetMapping("/users/{id}")
    public UserView get(@PathVariable long id) {
        return people.getUser(id);
    }

    @PutMapping("/users/{id}")
    public UserView update(@PathVariable long id, @Valid @RequestBody UserInput input) {
        return people.updateUser(id, input);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        people.deleteUser(id);
    }

    @GetMapping("/users/{id}/profile")
    public ProfileInput profile(@PathVariable long id) {
        return people.getProfile(id);
    }

    @PutMapping("/users/{id}/profile")
    public ProfileInput putProfile(@PathVariable long id, @Valid @RequestBody ProfileInput input) {
        return people.putProfile(id, input);
    }

    @DeleteMapping("/users/{id}/profile")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProfile(@PathVariable long id) {
        people.deleteProfile(id);
    }
}
