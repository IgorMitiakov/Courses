package com.example.TestProject.config;

import com.example.TestProject.model.AppUser;
import com.example.TestProject.model.Assignment;
import com.example.TestProject.model.Category;
import com.example.TestProject.model.Course;
import com.example.TestProject.model.CourseEnrollment;
import com.example.TestProject.model.Lesson;
import com.example.TestProject.model.enums.CourseLevel;
import com.example.TestProject.model.enums.EnrollmentStatus;
import com.example.TestProject.model.enums.UserRole;
import com.example.TestProject.repository.AppUserRepository;
import com.example.TestProject.repository.AssignmentRepository;
import com.example.TestProject.repository.CategoryRepository;
import com.example.TestProject.repository.CourseEnrollmentRepository;
import com.example.TestProject.repository.CourseRepository;
import com.example.TestProject.repository.LessonRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class SeedDataConfig {

    @Bean
    public ApplicationRunner seedData(AppUserRepository appUserRepository,
                                      CategoryRepository categoryRepository,
                                      CourseRepository courseRepository,
                                      LessonRepository lessonRepository,
                                      AssignmentRepository assignmentRepository,
                                      CourseEnrollmentRepository courseEnrollmentRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {
            if (appUserRepository.count() > 0) {
                return;
            }

            AppUser admin = createUser(appUserRepository, passwordEncoder, "Администратор платформы", "admin@courses.local", UserRole.ADMIN);
            AppUser instructor = createUser(appUserRepository, passwordEncoder, "Мария Петрова", "instructor@courses.local", UserRole.INSTRUCTOR);
            AppUser student = createUser(appUserRepository, passwordEncoder, "Иван Студентов", "student@courses.local", UserRole.STUDENT);

            Category backend = createCategory(categoryRepository, "Backend Development", "Курсы по Spring Boot, базам данных и построению API.", "backend-development");
            Category frontend = createCategory(categoryRepository, "Frontend Development", "Курсы по Angular, TypeScript и современному UI.", "frontend-development");
            createCategory(categoryRepository, "DevOps", "Автоматизация сборки, деплой и сопровождение приложений.", "devops");

            Course springCourse = createCourse(
                    courseRepository,
                    backend,
                    instructor,
                    "Spring Boot 4 для веб-платформ",
                    "Практический курс по построению безопасного backend для образовательных сервисов.",
                    "Студенты изучают архитектуру Spring Boot приложения, безопасность, JPA и тестирование REST API.",
                    CourseLevel.INTERMEDIATE,
                    24,
                    new BigDecimal("14990.00"),
                    "https://images.unsplash.com/photo-1516321318423-f06f85e504b3",
                    true
            );

            Course angularCourse = createCourse(
                    courseRepository,
                    frontend,
                    admin,
                    "Angular для клиентской части LMS",
                    "Разработка адаптивного интерфейса платформы онлайн-обучения на Angular.",
                    "В курсе разбираются маршрутизация, работа с REST API, авторизация и построение компонентов.",
                    CourseLevel.BEGINNER,
                    20,
                    new BigDecimal("12990.00"),
                    "https://images.unsplash.com/photo-1498050108023-c5249f4df085",
                    true
            );

            Lesson springLessonOne = createLesson(lessonRepository, springCourse, "Архитектура платформы", "Разбираем сущности и связи", "Контент урока о проектировании таблиц и слоев приложения.", null, 1);
            Lesson springLessonTwo = createLesson(lessonRepository, springCourse, "Безопасность и JWT", "Настройка ролей и токенов", "Контент урока о Spring Security, JWT и защите маршрутов.", null, 2);

            createAssignment(assignmentRepository, springLessonOne, "ER-диаграмма платформы", "Спроектировать связи между пользователями, курсами, уроками и записями.", LocalDate.now().plusDays(7), 100);
            createAssignment(assignmentRepository, springLessonTwo, "Реализовать защиту API", "Настроить регистрацию, логин и ограничение доступа по ролям.", LocalDate.now().plusDays(10), 100);

            Lesson angularLesson = createLesson(lessonRepository, angularCourse, "Структура Angular приложения", "Организация standalone-компонентов", "Контент урока о роутинге, сервисах и работе с HTTP клиентом.", null, 1);
            createAssignment(assignmentRepository, angularLesson, "Каталог курсов", "Сверстать страницу каталога курсов с фильтром по категориям.", LocalDate.now().plusDays(12), 80);

            CourseEnrollment enrollment = new CourseEnrollment();
            enrollment.setStudent(student);
            enrollment.setCourse(springCourse);
            enrollment.setStatus(EnrollmentStatus.ACTIVE);
            enrollment.setProgressPercent(35);
            courseEnrollmentRepository.save(enrollment);
        };
    }

    private AppUser createUser(AppUserRepository repository,
                               PasswordEncoder passwordEncoder,
                               String fullName,
                               String email,
                               UserRole role) {
        AppUser user = new AppUser();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("Password123!"));
        user.setRole(role);
        user.setEnabled(true);
        return repository.save(user);
    }

    private Category createCategory(CategoryRepository repository, String name, String description, String slug) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        category.setSlug(slug);
        return repository.save(category);
    }

    private Course createCourse(CourseRepository repository,
                                Category category,
                                AppUser instructor,
                                String title,
                                String shortDescription,
                                String description,
                                CourseLevel level,
                                Integer durationHours,
                                BigDecimal price,
                                String thumbnailUrl,
                                boolean published) {
        Course course = new Course();
        course.setCategory(category);
        course.setInstructor(instructor);
        course.setTitle(title);
        course.setShortDescription(shortDescription);
        course.setDescription(description);
        course.setLevel(level);
        course.setDurationHours(durationHours);
        course.setPrice(price);
        course.setThumbnailUrl(thumbnailUrl);
        course.setPublished(published);
        return repository.save(course);
    }

    private Lesson createLesson(LessonRepository repository,
                                Course course,
                                String title,
                                String summary,
                                String content,
                                String videoUrl,
                                Integer position) {
        Lesson lesson = new Lesson();
        lesson.setCourse(course);
        lesson.setTitle(title);
        lesson.setSummary(summary);
        lesson.setContent(content);
        lesson.setVideoUrl(videoUrl);
        lesson.setPosition(position);
        return repository.save(lesson);
    }

    private Assignment createAssignment(AssignmentRepository repository,
                                        Lesson lesson,
                                        String title,
                                        String description,
                                        LocalDate dueDate,
                                        Integer maxScore) {
        Assignment assignment = new Assignment();
        assignment.setLesson(lesson);
        assignment.setTitle(title);
        assignment.setDescription(description);
        assignment.setDueDate(dueDate);
        assignment.setMaxScore(maxScore);
        return repository.save(assignment);
    }
}
