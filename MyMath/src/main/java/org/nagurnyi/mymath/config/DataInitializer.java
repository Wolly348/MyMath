package org.nagurnyi.mymath.config;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.entity.Course;
import org.nagurnyi.mymath.entity.CourseStatus;
import org.nagurnyi.mymath.entity.Difficulty;
import org.nagurnyi.mymath.entity.Role;
import org.nagurnyi.mymath.entity.Topic;
import org.nagurnyi.mymath.entity.User;
import org.nagurnyi.mymath.repository.CourseRepository;
import org.nagurnyi.mymath.repository.TopicRepository;
import org.nagurnyi.mymath.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Order(1)
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TopicRepository topicRepository;
    private final CourseRepository courseRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        getOrCreateUser(
                "Адміністратор",
                "admin@mymath.com",
                "admin",
                Role.ADMIN,
                true
        );

        User teacher1 = getOrCreateUser(
                "Олена Ковальчук",
                "teacher1@mymath.com",
                "teacher",
                Role.TEACHER,
                true
        );

        User teacher2 = getOrCreateUser(
                "Андрій Мельник",
                "teacher2@mymath.com",
                "teacher",
                Role.TEACHER,
                true
        );

        User teacher3 = getOrCreateUser(
                "Марія Шевченко",
                "teacher3@mymath.com",
                "teacher",
                Role.TEACHER,
                true
        );

        User teacher4 = getOrCreateUser(
                "Ігор Бондаренко",
                "teacher4@mymath.com",
                "teacher",
                Role.TEACHER,
                true
        );

        getOrCreateUser(
                "Тестовий учень",
                "student@mymath.com",
                "student",
                Role.STUDENT,
                true
        );

        seedTopicsAndCourses(List.of(teacher1, teacher2, teacher3, teacher4));
    }

    private User getOrCreateUser(
            String name,
            String email,
            String password,
            Role role,
            boolean approved
    ) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User user = User.builder()
                    .name(name)
                    .email(email)
                    .passwordHash(passwordEncoder.encode(password))
                    .role(role)
                    .approved(approved)
                    .createdAt(LocalDateTime.now())
                    .build();

            return userRepository.save(user);
        });
    }

    private void seedTopicsAndCourses(List<User> teachers) {
        List<TopicData> topicDataList = List.of(
                new TopicData("Звичайні та десяткові дроби", 6),
                new TopicData("Відношення та відсотки", 6),

                new TopicData("Алгебраїчні вирази", 7),
                new TopicData("Найпростіші геометричні фігури", 7),
                new TopicData("Коло та круг", 7),
                new TopicData("Трикутники", 7),

                new TopicData("Функціональні залежності", 8),
                new TopicData("Раціональні вирази", 8),
                new TopicData("Прямокутні трикутники", 8),
                new TopicData("Чотирикутники", 8),
                new TopicData("Системи рівнянь з двома змінними", 8),
                new TopicData("Квадратні рівняння", 8),

                new TopicData("Нерівності", 9),
                new TopicData("Квадратні функції", 9),
                new TopicData("Числові послідовності", 9),
                new TopicData("Розв’язування трикутників", 9),
                new TopicData("Декартова система координат", 9),
                new TopicData("Вектори", 9),
                new TopicData("Геометричні перетворення", 9)
        );

        for (int topicIndex = 0; topicIndex < topicDataList.size(); topicIndex++) {
            TopicData topicData = topicDataList.get(topicIndex);
            Topic topic = getOrCreateTopic(topicData.name(), topicData.gradeLevel());

            createMixedCoursesForTopic(topic, topicIndex, teachers);
        }
    }

    private void createMixedCoursesForTopic(Topic topic, int topicIndex, List<User> teachers) {
        Difficulty[] difficulties = {
                Difficulty.LOW,
                Difficulty.MEDIUM,
                Difficulty.HIGH
        };

        for (int difficultyIndex = 0; difficultyIndex < difficulties.length; difficultyIndex++) {
            Difficulty difficulty = difficulties[difficultyIndex];

            User teacher = teachers.get((topicIndex + difficultyIndex) % teachers.size());

            CourseStatus status = shouldBeFinished(topicIndex, difficultyIndex)
                    ? CourseStatus.FINISHED
                    : CourseStatus.ACTIVE;

            getOrCreateCourse(teacher, topic, difficulty, status);
        }
    }

    private boolean shouldBeFinished(int topicIndex, int difficultyIndex) {
        return (topicIndex == 1 && difficultyIndex == 0)
                || (topicIndex == 4 && difficultyIndex == 2)
                || (topicIndex == 8 && difficultyIndex == 1)
                || (topicIndex == 12 && difficultyIndex == 0)
                || (topicIndex == 16 && difficultyIndex == 2);
    }

    private Topic getOrCreateTopic(String name, Integer gradeLevel) {
        return topicRepository.findAll()
                .stream()
                .filter(topic -> topic.getName().equals(name))
                .findFirst()
                .orElseGet(() -> {
                    Topic topic = Topic.builder()
                            .name(name)
                            .gradeLevel(gradeLevel)
                            .build();

                    return topicRepository.save(topic);
                });
    }

    private Course getOrCreateCourse(
            User teacher,
            Topic topic,
            Difficulty difficulty,
            CourseStatus status
    ) {
        return courseRepository.findAll()
                .stream()
                .filter(course ->
                        course.getTeacher() != null
                                && course.getTeacher().getId().equals(teacher.getId())
                                && course.getTopic() != null
                                && course.getTopic().getId().equals(topic.getId())
                                && course.getDifficulty() == difficulty
                )
                .findFirst()
                .orElseGet(() -> {
                    Course course = Course.builder()
                            .teacher(teacher)
                            .topic(topic)
                            .difficulty(difficulty)
                            .status(status)
                            .createdAt(LocalDateTime.now())
                            .finishedAt(status == CourseStatus.FINISHED ? LocalDateTime.now() : null)
                            .build();

                    return courseRepository.save(course);
                });
    }

    private record TopicData(String name, Integer gradeLevel) {
    }
}