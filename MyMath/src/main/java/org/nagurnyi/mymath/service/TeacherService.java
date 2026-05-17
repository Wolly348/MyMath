package org.nagurnyi.mymath.service;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.*;
import org.nagurnyi.mymath.entity.*;
import org.nagurnyi.mymath.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private final UserRepository userRepository;
    private final TopicRepository topicRepository;
    private final CourseRepository courseRepository;
    private final CourseRatingRepository courseRatingRepository;
    private final CourseBlockRepository courseBlockRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;

    public ResponseEntity<?> getTeacherCourses(Long teacherId) {
        User teacher = userRepository.findById(teacherId).orElse(null);

        if (teacher == null || teacher.getRole() != Role.TEACHER) {
            return ResponseEntity.badRequest().body(Map.of("message", "Викладача не знайдено"));
        }

        return ResponseEntity.ok(courseRepository.findByTeacher(teacher));
    }

    public ResponseEntity<?> createCourse(CreateCourseRequest request) {
        User teacher = userRepository.findById(request.getTeacherId()).orElse(null);
        Topic topic = topicRepository.findById(request.getTopicId()).orElse(null);

        if (teacher == null || teacher.getRole() != Role.TEACHER) {
            return ResponseEntity.badRequest().body(Map.of("message", "Викладача не знайдено"));
        }

        if (!teacher.isApproved()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Обліковий запис викладача ще не підтверджено"));
        }

        if (topic == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Тему не знайдено"));
        }

        if (request.getDifficulty() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Оберіть складність курсу"));
        }

        Course course = Course.builder()
                .teacher(teacher)
                .topic(topic)
                .difficulty(request.getDifficulty())
                .status(CourseStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(courseRepository.save(course));
    }

    public TeacherCourseDetailsResponse getTeacherCourseDetails(Long teacherId, Long courseId) {
        Course course = getTeacherCourseOrThrow(teacherId, courseId);

        Double averageRating = 0.0;

        var ratings = courseRatingRepository.findByCourse(course);
        if (ratings != null && !ratings.isEmpty()) {
            averageRating = ratings.stream()
                    .mapToInt(r -> r.getRatingValue())
                    .average()
                    .orElse(0.0);
        }

        return TeacherCourseDetailsResponse.builder()
                .id(course.getId())
                .topicName(course.getTopic().getName())
                .gradeLevel(course.getTopic().getGradeLevel())
                .difficulty(course.getDifficulty())
                .status(course.getStatus())
                .teacherName(course.getTeacher().getName())
                .teacherEmail(course.getTeacher().getEmail())
                .teacherAvatar(course.getTeacher().getAvatarData())
                .averageRating(averageRating)
                .build();
    }

    public Course finishCourse(Long teacherId, Long courseId) {
        Course course = getTeacherCourseOrThrow(teacherId, courseId);

        course.setStatus(CourseStatus.FINISHED);
        course.setFinishedAt(LocalDateTime.now());

        return courseRepository.save(course);
    }

    public List<CourseBlockViewResponse> getCourseBlocks(Long teacherId, Long courseId) {
        Course course = getTeacherCourseOrThrow(teacherId, courseId);

        return courseBlockRepository.findByCourseOrderByPositionAsc(course)
                .stream()
                .map(this::mapBlockToResponse)
                .toList();
    }

    public CourseBlock createCourseBlock(Long teacherId, CourseBlockRequest request) {
        if (request.getCourseId() == null) {
            throw new RuntimeException("Курс не вказано");
        }

        Course course = getTeacherCourseOrThrow(teacherId, request.getCourseId());

        if (course.getStatus() == CourseStatus.FINISHED) {
            throw new RuntimeException("Неможливо додавати блоки до завершеного курсу");
        }

        if (request.getBlockType() == null) {
            throw new RuntimeException("Тип блоку не вказано");
        }

        int nextPosition = getNextBlockPosition(course);

        String title = request.getTitle();

        if (title == null || title.isBlank()) {
            title = request.getBlockType() == BlockType.THEORY
                    ? "Теоретичний блок"
                    : "Тестовий блок";
        }

        CourseBlock block = CourseBlock.builder()
                .course(course)
                .title(title)
                .blockType(request.getBlockType())
                .content(request.getContent())
                .imageData(request.getImageData())
                .position(nextPosition)
                .build();

        return courseBlockRepository.save(block);
    }

    public CourseBlock createTestCourseBlock(Long teacherId, CourseTestBlockRequest request) {
        if (request.getCourseId() == null) {
            throw new RuntimeException("Курс не вказано");
        }

        Course course = getTeacherCourseOrThrow(teacherId, request.getCourseId());

        if (course.getStatus() == CourseStatus.FINISHED) {
            throw new RuntimeException("Неможливо додавати блоки до завершеного курсу");
        }

        validateTestQuestions(request.getQuestions());

        int nextPosition = getNextBlockPosition(course);

        String title = request.getTitle();
        if (title == null || title.isBlank()) {
            title = "Тестовий блок";
        }

        CourseBlock block = CourseBlock.builder()
                .course(course)
                .title(title)
                .blockType(BlockType.TEST)
                .content(null)
                .imageData(null)
                .position(nextPosition)
                .build();

        CourseBlock savedBlock = courseBlockRepository.save(block);

        saveQuestionsForBlock(savedBlock, request.getQuestions());

        return savedBlock;
    }

    public CourseBlock updateCourseBlock(Long teacherId, Long blockId, CourseBlockRequest request) {
        CourseBlock block = getTeacherBlockOrThrow(teacherId, blockId);
        Course course = block.getCourse();

        if (course.getStatus() == CourseStatus.FINISHED) {
            throw new RuntimeException("Неможливо змінювати блоки завершеного курсу");
        }

        if (block.getBlockType() != BlockType.THEORY) {
            throw new RuntimeException("Цей метод призначений лише для теоретичних блоків");
        }

        if (request.getContent() != null) {
            block.setContent(request.getContent());
        }

        if (request.getImageData() != null) {
            block.setImageData(request.getImageData());
        }

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            block.setTitle(request.getTitle());
        }

        return courseBlockRepository.save(block);
    }

    public CourseBlock updateTestCourseBlock(Long teacherId, Long blockId, CourseTestBlockRequest request) {
        CourseBlock block = getTeacherBlockOrThrow(teacherId, blockId);
        Course course = block.getCourse();

        if (course.getStatus() == CourseStatus.FINISHED) {
            throw new RuntimeException("Неможливо змінювати блоки завершеного курсу");
        }

        if (block.getBlockType() != BlockType.TEST) {
            throw new RuntimeException("Цей блок не є тестовим");
        }

        validateTestQuestions(request.getQuestions());

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            block.setTitle(request.getTitle());
        }

        deleteQuestionsForBlock(block);
        saveQuestionsForBlock(block, request.getQuestions());

        return courseBlockRepository.save(block);
    }

    public void deleteCourseBlock(Long teacherId, Long blockId) {
        CourseBlock block = getTeacherBlockOrThrow(teacherId, blockId);
        Course course = block.getCourse();

        if (course.getStatus() == CourseStatus.FINISHED) {
            throw new RuntimeException("Неможливо видаляти блоки завершеного курсу");
        }

        deleteQuestionsForBlock(block);
        courseBlockRepository.delete(block);
    }

    private Course getTeacherCourseOrThrow(Long teacherId, Long courseId) {
        Course course = courseRepository.findById(courseId).orElse(null);

        if (course == null) {
            throw new RuntimeException("Курс не знайдено");
        }

        if (course.getTeacher() == null || !course.getTeacher().getId().equals(teacherId)) {
            throw new RuntimeException("Цей курс не належить викладачу");
        }

        return course;
    }

    private CourseBlock getTeacherBlockOrThrow(Long teacherId, Long blockId) {
        CourseBlock block = courseBlockRepository.findById(blockId).orElse(null);

        if (block == null) {
            throw new RuntimeException("Блок не знайдено");
        }

        Course course = block.getCourse();

        if (course == null || course.getTeacher() == null || !course.getTeacher().getId().equals(teacherId)) {
            throw new RuntimeException("Цей блок не належить викладачу");
        }

        return block;
    }

    private int getNextBlockPosition(Course course) {
        return courseBlockRepository.findByCourseOrderByPositionAsc(course)
                .stream()
                .map(CourseBlock::getPosition)
                .filter(position -> position != null)
                .max(Comparator.naturalOrder())
                .orElse(0) + 1;
    }

    private void validateTestQuestions(List<TestQuestionRequest> questions) {
        if (questions == null || questions.isEmpty()) {
            throw new RuntimeException("Додайте хоча б одне питання");
        }

        for (TestQuestionRequest question : questions) {
            if (question.getQuestionText() == null || question.getQuestionText().isBlank()) {
                throw new RuntimeException("Текст питання не може бути порожнім");
            }

            if (question.getOptions() == null || question.getOptions().size() < 2) {
                throw new RuntimeException("Кожне питання повинно мати щонайменше два варіанти відповіді");
            }

            long correctCount = question.getOptions()
                    .stream()
                    .filter(option -> Boolean.TRUE.equals(option.getCorrect()))
                    .count();

            if (correctCount != 1) {
                throw new RuntimeException("Кожне питання повинно мати рівно одну правильну відповідь");
            }

            for (TestOptionRequest option : question.getOptions()) {
                if (option.getOptionText() == null || option.getOptionText().isBlank()) {
                    throw new RuntimeException("Варіант відповіді не може бути порожнім");
                }
            }
        }
    }

    private void saveQuestionsForBlock(CourseBlock block, List<TestQuestionRequest> questions) {
        for (TestQuestionRequest questionRequest : questions) {
            Question question = Question.builder()
                    .courseBlock(block)
                    .questionText(questionRequest.getQuestionText())
                    .createdAt(LocalDateTime.now())
                    .build();

            Question savedQuestion = questionRepository.save(question);

            for (TestOptionRequest optionRequest : questionRequest.getOptions()) {
                AnswerOption option = AnswerOption.builder()
                        .question(savedQuestion)
                        .optionText(optionRequest.getOptionText())
                        .isCorrect(Boolean.TRUE.equals(optionRequest.getCorrect()))
                        .build();

                answerOptionRepository.save(option);
            }
        }
    }

    private void deleteQuestionsForBlock(CourseBlock block) {
        List<Question> questions = questionRepository.findByCourseBlock(block);

        for (Question question : questions) {
            List<AnswerOption> options = answerOptionRepository.findByQuestion(question);
            answerOptionRepository.deleteAll(options);
        }

        questionRepository.deleteAll(questions);
    }

    private CourseBlockViewResponse mapBlockToResponse(CourseBlock block) {
        List<QuestionViewResponse> questionResponses = List.of();

        if (block.getBlockType() == BlockType.TEST) {
            questionResponses = questionRepository.findByCourseBlock(block)
                    .stream()
                    .map(question -> QuestionViewResponse.builder()
                            .id(question.getId())
                            .questionText(question.getQuestionText())
                            .options(answerOptionRepository.findByQuestion(question)
                                    .stream()
                                    .map(option -> AnswerOptionViewResponse.builder()
                                            .id(option.getId())
                                            .optionText(option.getOptionText())
                                            .correct(option.getIsCorrect())
                                            .build())
                                    .toList())
                            .build())
                    .toList();
        }

        return CourseBlockViewResponse.builder()
                .id(block.getId())
                .title(block.getTitle())
                .blockType(block.getBlockType())
                .content(block.getContent())
                .imageData(block.getImageData())
                .position(block.getPosition())
                .questions(questionResponses)
                .build();
    }
}
