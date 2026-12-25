package ru.orm.platform.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.orm.platform.dto.CatalogData.NamedInput;
import ru.orm.platform.dto.CatalogData.NamedView;
import ru.orm.platform.entity.Category;
import ru.orm.platform.entity.Tag;
import ru.orm.platform.repository.CategoryRepository;
import ru.orm.platform.repository.TagRepository;

import java.util.List;

import static ru.orm.platform.service.Entities.require;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DictionaryService {
    private final CategoryRepository categories;
    private final TagRepository tags;

    public List<NamedView> categories() {
        return categories.findAll(Sort.by("id")).stream().map(DictionaryService::view).toList();
    }

    public List<NamedView> tags() {
        return tags.findAll(Sort.by("id")).stream().map(DictionaryService::view).toList();
    }

    @Transactional
    public NamedView createCategory(NamedInput input) {
        Category category = new Category();
        category.setName(input.name().strip());
        return view(categories.save(category));
    }

    @Transactional
    public NamedView createTag(NamedInput input) {
        Tag tag = new Tag();
        tag.setName(input.name().strip());
        return view(tags.save(tag));
    }

    @Transactional
    public NamedView updateCategory(long id, NamedInput input) {
        Category category = category(id);
        category.setName(input.name().strip());
        return view(category);
    }

    @Transactional
    public NamedView updateTag(long id, NamedInput input) {
        Tag tag = tag(id);
        tag.setName(input.name().strip());
        return view(tag);
    }

    @Transactional
    public void deleteCategory(long id) {
        categories.delete(category(id));
    }

    @Transactional
    public void deleteTag(long id) {
        tags.delete(tag(id));
    }

    Category category(long id) {
        return require(categories, id, "категория");
    }

    Tag tag(long id) {
        return require(tags, id, "тег");
    }

    static NamedView view(Category category) {
        return new NamedView(category.getId(), category.getName());
    }

    static NamedView view(Tag tag) {
        return new NamedView(tag.getId(), tag.getName());
    }
}
