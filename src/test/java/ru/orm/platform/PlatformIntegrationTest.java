package ru.orm.platform;

import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ru.orm.platform.dto.CatalogData.*;
import ru.orm.platform.dto.LearningData.*;
import ru.orm.platform.dto.QuizData.*;
import ru.orm.platform.entity.*;
import ru.orm.platform.repository.*;
import ru.orm.platform.service.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PlatformIntegrationTest {
    @Autowired PeopleService people;
    @Autowired DictionaryService dictionaries;
    @Autowired CourseService courses;
    @Autowired ContentService content;
    @Autowired EnrollmentService enrollments;
    @Autowired AssignmentService assignments;
    @Autowired QuizService quizzes;
    @Autowired ReviewService reviews;
    @Autowired CourseRepository courseRepository;
    @Autowired CourseModuleRepository moduleRepository;
    @Autowired LessonRepository lessonRepository;
    @Autowired UserRepository userRepository;
    @Autowired CategoryRepository categoryRepository;
    @Autowired TagRepository tagRepository;
    @Autowired SubmissionRepository submissionRepository;
    @Autowired QuizSubmissionRepository quizSubmissionRepository;
    @Autowired JdbcTemplate jdbc;
    @Autowired MockMvc mvc;

    private UserView teacher;
    private UserView student;
    private NamedView category;
    private CourseSummary course;
    private ModuleView module;
    private LessonView lesson;

    @BeforeEach
    void createFixture() {
        teacher = people.createUser(new UserInput("Преподаватель", UUID.randomUUID() + "@example.test", Role.TEACHER));
        student = people.createUser(new UserInput("Студент", UUID.randomUUID() + "@example.test", Role.STUDENT));
        category = dictionaries.createCategory(new NamedInput("Категория " + UUID.randomUUID()));
        course = courses.create(new CourseInput("Основы Hibernate", "Описание", category.id(), teacher.id(), Set.of()));
        module = content.createModule(course.id(), new ModuleInput("Отображение", 1));
        lesson = content.createLesson(module.id(), new LessonInput("Сущности", 1, "Введение в JPA"));
    }

    @Test
    void createsAllTables() {
        List<String> tables = jdbc.queryForList("""
                select lower(table_name) from information_schema.tables where lower(table_schema) = 'public'
                """, String.class);
        assertThat(tables).contains("platform_users", "profiles", "categories", "tags", "courses", "course_tag",
                "course_modules", "lessons", "materials", "enrollments", "assignments", "submissions",
                "quizzes", "questions", "answer_options", "quiz_submissions", "course_reviews");
    }

    @Test
    void savesGraphByCascade() {
        Course aggregate = new Course();
        aggregate.setTitle("Курс с каскадом");
        aggregate.setTeacher(userRepository.findById(teacher.id()).orElseThrow());
        aggregate.setCategory(categoryRepository.findById(category.id()).orElseThrow());
        CourseModule child = new CourseModule();
        child.setTitle("Модуль");
        child.setCourse(aggregate);
        aggregate.getModules().add(child);
        Lesson nested = new Lesson();
        nested.setTitle("Урок");
        nested.setModule(child);
        child.getLessons().add(nested);

        Course saved = courseRepository.saveAndFlush(aggregate);
        assertThat(courses.get(saved.getId()).modules().get(0).lessons())
                .extracting(LessonView::title).containsExactly("Урок");
    }

    @Test
    void detachedCourseDoesNotLoadModules() {
        Course detached = courseRepository.findById(course.id()).orElseThrow();
        assertThatThrownBy(() -> detached.getModules().size()).isInstanceOf(LazyInitializationException.class);
    }

    @Test
    void dtoContainsLoadedStructureOutsideTransaction() {
        CourseView view = courses.get(course.id());
        assertThat(view.modules()).extracting(ModuleView::id).containsExactly(module.id());
        assertThat(view.modules().get(0).lessons()).extracting(LessonView::id).containsExactly(lesson.id());
    }

    @Test
    void updatesCourseAndLinksTag() {
        NamedView tag = dictionaries.createTag(new NamedInput("Тег " + UUID.randomUUID()));
        courses.update(course.id(), new CourseInput("Новое название", "Новый текст",
                category.id(), teacher.id(), Set.of(tag.id())));
        CourseSummary updated = courses.get(course.id()).course();
        assertThat(updated.title()).isEqualTo("Новое название");
        assertThat(updated.description()).isEqualTo("Новый текст");
        assertThat(updated.tags()).containsExactly(tag);
        courses.delete(course.id());
        assertThat(tagRepository.existsById(tag.id())).isTrue();
    }

    @Test
    void courseDeletionCascadesToLearningData() {
        enrollments.enroll(course.id(), student.id());
        AssignmentView assignment = createAssignment(null);
        SubmissionView submission = assignments.submit(assignment.id(), new SubmissionInput(student.id(), "Ответ"));
        QuizView quiz = quizzes.create(module.id(), quizInput());
        ResultView result = quizzes.take(quiz.id(), new AttemptInput(student.id(), Map.of()));
        reviews.put(course.id(), student.id(), new ReviewInput(5, "Отзыв"));

        courses.delete(course.id());

        assertThat(courseRepository.existsById(course.id())).isFalse();
        assertThat(moduleRepository.existsById(module.id())).isFalse();
        assertThat(lessonRepository.existsById(lesson.id())).isFalse();
        assertThat(submissionRepository.existsById(submission.id())).isFalse();
        assertThat(quizSubmissionRepository.existsById(result.id())).isFalse();
        assertThat(userRepository.existsById(student.id())).isTrue();
    }

    @Test
    void referencedCategoryCannotBeDeleted() {
        assertThatThrownBy(() -> dictionaries.deleteCategory(category.id()))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(categoryRepository.existsById(category.id())).isTrue();
    }

    @Test
    void maintainsOneProfilePerUser() {
        people.putProfile(student.id(), new ProfileInput("Первая версия", null));
        people.putProfile(student.id(), new ProfileInput("Вторая версия", null));
        assertThat(people.getProfile(student.id()).bio()).isEqualTo("Вторая версия");
        people.deleteProfile(student.id());
        assertThatThrownBy(() -> people.getProfile(student.id())).isInstanceOf(PlatformException.class);
    }

    @Test
    void updatesAndDeletesLessonMaterial() {
        MaterialView material = content.createMaterial(lesson.id(), new MaterialInput("Статья", "https://example.test"));
        content.updateMaterial(material.id(), new MaterialInput("Справочник", "https://example.test/docs"));
        assertThat(content.getLesson(lesson.id()).materials()).extracting(MaterialView::title)
                .containsExactly("Справочник");
        content.deleteMaterial(material.id());
        assertThat(content.getLesson(lesson.id()).materials()).isEmpty();
    }

    @Test
    void enrollmentSupportsBothDirectionsAndWithdrawal() {
        EnrollmentView enrollment = enrollments.enroll(course.id(), student.id());
        assertThat(enrollment.studentId()).isEqualTo(student.id());
        assertThat(enrollments.students(course.id())).containsExactly(student);
        assertThat(enrollments.courses(student.id())).extracting(CourseSummary::id).containsExactly(course.id());
        enrollments.withdraw(course.id(), student.id());
        assertThat(enrollments.students(course.id())).isEmpty();
    }

    @Test
    void enrollmentRejectsDuplicateAndTeacher() {
        enrollments.enroll(course.id(), student.id());
        assertThatThrownBy(() -> enrollments.enroll(course.id(), student.id()))
                .isInstanceOf(PlatformException.class).hasMessage("Студент уже записан на курс");
        assertThatThrownBy(() -> enrollments.enroll(course.id(), teacher.id()))
                .isInstanceOf(PlatformException.class);
    }

    @Test
    void homeworkCanBeSubmittedOnceAndGraded() {
        enrollments.enroll(course.id(), student.id());
        AssignmentView assignment = createAssignment(null);
        assertThat(assignments.studentAssignments(student.id())).containsExactly(assignment);
        SubmissionView submission = assignments.submit(assignment.id(), new SubmissionInput(student.id(), "Ответ"));
        assertThat(submission.score()).isNull();
        assertThatThrownBy(() -> assignments.submit(assignment.id(), new SubmissionInput(student.id(), "Повтор")))
                .isInstanceOf(PlatformException.class);
        assertThatThrownBy(() -> assignments.grade(submission.id(), new GradeInput(teacher.id(), 11, null)))
                .isInstanceOf(PlatformException.class);
        assignments.grade(submission.id(), new GradeInput(teacher.id(), 8, "Хорошая работа"));
        assertThat(assignments.assignmentSubmissions(assignment.id())).extracting(SubmissionView::score)
                .containsExactly(8);
        assertThat(assignments.studentSubmissions(student.id())).extracting(SubmissionView::feedback)
                .containsExactly("Хорошая работа");
    }

    @Test
    void closedAssignmentRejectsSubmissions() {
        enrollments.enroll(course.id(), student.id());
        AssignmentView assignment = createAssignment(Instant.now().minusSeconds(60));
        assertThatThrownBy(() -> assignments.submit(assignment.id(), new SubmissionInput(student.id(), "Ответ")))
                .isInstanceOf(PlatformException.class).hasMessage("Срок сдачи задания истёк");
    }

    @Test
    void quizCanBeUpdatedBeforeFirstAttempt() {
        QuizView quiz = quizzes.create(module.id(), quizInput());
        QuizInput replacement = new QuizInput("Обновлённый тест", quizInput().questions());
        long questionId = quiz.questions().get(0).id();
        QuizView changed = quizzes.update(quiz.id(), replacement);
        assertThat(changed.title()).isEqualTo(replacement.title());
        assertThat(changed.questions().get(0).id()).isNotEqualTo(questionId);
        assertThat(quizzes.get(quiz.id())).isEqualTo(changed);
    }

    @Test
    void quizScoresAnswersAndSavesResults() {
        enrollments.enroll(course.id(), student.id());
        QuizView quiz = quizzes.create(module.id(), quizInput());
        QuestionView question = quiz.questions().get(0);
        assertThatThrownBy(() -> quizzes.take(quiz.id(), new AttemptInput(student.id(), Map.of(Long.MAX_VALUE, Set.of()))))
                .isInstanceOf(PlatformException.class);
        ResultView result = quizzes.take(quiz.id(),
                new AttemptInput(student.id(), Map.of(question.id(), Set.of(question.options().get(0).id()))));
        assertThat(result.score()).isEqualTo(result.maxScore()).isOne();
        assertThat(quizzes.quizResults(quiz.id())).extracting(ResultView::id).containsExactly(result.id());
        assertThat(quizzes.studentResults(student.id())).extracting(ResultView::id).containsExactly(result.id());
        assertThatThrownBy(() -> quizzes.update(quiz.id(), quizInput())).isInstanceOf(PlatformException.class);
    }

    @Test
    void apiValidatesRequestsAndRespondsInRussian() throws Exception {
        mvc.perform(post("/api/courses").contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Проверьте поля запроса"))
                .andExpect(jsonPath("$.errors.length()").value(3))
                .andExpect(jsonPath("$.errors[*].message").value(org.hamcrest.Matchers.hasItem("Заполните обязательное поле")));
        mvc.perform(get("/api/courses/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Ресурс не найден"));
        mvc.perform(post("/api/courses/{id}/enroll", course.id()).param("user", String.valueOf(student.id())))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/courses/{id}/enroll", course.id()).param("user", String.valueOf(student.id())))
                .andExpect(status().isConflict());
        mvc.perform(delete("/api/courses/{id}/enroll", course.id()).param("user", String.valueOf(student.id())))
                .andExpect(status().isNoContent());
    }

    @Test
    void apiReturnsStructureWithoutLeakingQuizAnswers() throws Exception {
        QuizView quiz = quizzes.create(module.id(), quizInput());
        mvc.perform(get("/api/courses/{id}", course.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modules[0].lessons[0].id").value(lesson.id()))
                .andExpect(jsonPath("$.modules[0].quizId").value(quiz.id()));
        mvc.perform(get("/api/quizzes/{id}", quiz.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questions[0].options[0].correct").doesNotExist());
    }

    private AssignmentView createAssignment(Instant dueAt) {
        return assignments.create(lesson.id(), new AssignmentInput(teacher.id(), "Практика", "Опишите сущность", dueAt, 10));
    }

    private static QuizInput quizInput() {
        return new QuizInput("Тест", List.of(
                new QuestionInput("Как обозначить первичный ключ?", QuestionType.SINGLE_CHOICE,
                        List.of(new OptionInput("@Id", true), new OptionInput("@Column", false)))));
    }
}
