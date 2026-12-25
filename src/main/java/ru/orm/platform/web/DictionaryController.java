package ru.orm.platform.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.orm.platform.dto.CatalogData.*;
import ru.orm.platform.service.DictionaryService;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DictionaryController {
    private final DictionaryService dictionary;

    @GetMapping("/categories")
    public List<NamedView> categories() {
        return dictionary.categories();
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public NamedView createCategory(@Valid @RequestBody NamedInput input) {
        return dictionary.createCategory(input);
    }

    @PutMapping("/categories/{id}")
    public NamedView updateCategory(@PathVariable long id, @Valid @RequestBody NamedInput input) {
        return dictionary.updateCategory(id, input);
    }

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable long id) {
        dictionary.deleteCategory(id);
    }

    @GetMapping("/tags")
    public List<NamedView> tags() {
        return dictionary.tags();
    }

    @PostMapping("/tags")
    @ResponseStatus(HttpStatus.CREATED)
    public NamedView createTag(@Valid @RequestBody NamedInput input) {
        return dictionary.createTag(input);
    }

    @PutMapping("/tags/{id}")
    public NamedView updateTag(@PathVariable long id, @Valid @RequestBody NamedInput input) {
        return dictionary.updateTag(id, input);
    }

    @DeleteMapping("/tags/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTag(@PathVariable long id) {
        dictionary.deleteTag(id);
    }
}
