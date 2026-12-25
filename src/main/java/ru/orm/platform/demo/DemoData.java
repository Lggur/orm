package ru.orm.platform.demo;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.orm.platform.dto.CatalogData.*;
import ru.orm.platform.dto.LearningData.*;
import ru.orm.platform.dto.QuizData.*;
import ru.orm.platform.entity.QuestionType;
import ru.orm.platform.entity.Role;
import ru.orm.platform.repository.UserRepository;
import ru.orm.platform.service.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@Profile("demo")
@RequiredArgsConstructor
@Slf4j
public class DemoData implements ApplicationRunner {
    private static final String TEACHER_EMAIL = "teacher@example.test";

    private final UserRepository users;
    private final PeopleService people;
    private final DictionaryService dictionary;
    private final CourseService courses;
    private final ContentService content;
    private final EnrollmentService enrollments;
    private final AssignmentService assignments;
    private final QuizService quizzes;
    private final ReviewService reviews;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.findByEmail(TEACHER_EMAIL).isPresent()) {
            return;
        }
        UserView teacher = people.createUser(new UserInput("Анна Воронова", TEACHER_EMAIL, Role.TEACHER));
        UserView student = people.createUser(new UserInput("Илья Крылов", "student@example.test", Role.STUDENT));
        people.createUser(new UserInput("Мария Орлова", "student2@example.test", Role.STUDENT));
        people.putProfile(teacher.id(), new ProfileInput("Преподаватель Java и баз данных", null));

        NamedView category = dictionary.createCategory(new NamedInput("Программирование"));
        NamedView tag = dictionary.createTag(new NamedInput("Hibernate"));
        CourseSummary course = courses.create(new CourseInput("Основы Hibernate",
                "Свяжите Java-модель с PostgreSQL и разберитесь, как Hibernate загружает данные.",
                category.id(), teacher.id(), Set.of(tag.id())));
        ModuleView mapping = content.createModule(course.id(), new ModuleInput("Сущности и связи", 1));
        ModuleView loading = content.createModule(course.id(), new ModuleInput("Загрузка данных", 2));
        LessonView lesson = content.createLesson(mapping.id(), new LessonInput("Отображение сущности", 1,
                "Аннотация @Entity регистрирует класс в JPA. Поле с @Id задаёт первичный ключ."));
        content.createLesson(loading.id(), new LessonInput("Ленивые коллекции", 1,
                "Коллекция загружается, когда приложение впервые обращается к ней внутри сессии."));
        content.createMaterial(lesson.id(), new MaterialInput("Справочник Hibernate",
                "https://hibernate.org/orm/documentation/"));

        enrollments.enroll(course.id(), student.id());
        AssignmentView assignment = assignments.create(lesson.id(), new AssignmentInput(teacher.id(),
                "Смоделируйте сущность «Книга»", "Укажите имя таблицы и обозначьте первичный ключ.", null, 10));
        SubmissionView submission = assignments.submit(assignment.id(), new SubmissionInput(student.id(),
                "Сущность Book хранится в таблице books. Идентификатор Long id помечен @Id."));
        assignments.grade(submission.id(), new GradeInput(teacher.id(), 9, "Укажите стратегию генерации ключа."));

        QuizView quiz = quizzes.create(mapping.id(), new QuizInput("Проверка по сущностям", List.of(
                new QuestionInput("Какая аннотация задаёт первичный ключ?", QuestionType.SINGLE_CHOICE,
                        List.of(new OptionInput("@Id", true), new OptionInput("@Column", false))))));
        QuestionView question = quiz.questions().get(0);
        quizzes.take(quiz.id(), new AttemptInput(student.id(),
                Map.of(question.id(), Set.of(question.options().get(0).id()))));
        reviews.put(course.id(), student.id(), new ReviewInput(5, "Понятный пример отображения сущности."));
        log.info("Подготовлен демонстрационный курс «{}»", course.title());
    }
}
