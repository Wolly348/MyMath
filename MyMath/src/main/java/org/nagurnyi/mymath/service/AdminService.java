package org.nagurnyi.mymath.service;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.AnswerOptionViewResponse;
import org.nagurnyi.mymath.dto.CourseBlockViewResponse;
import org.nagurnyi.mymath.dto.QuestionViewResponse;
import org.nagurnyi.mymath.entity.*;
import org.nagurnyi.mymath.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final TeacherRequestRepository teacherRequestRepository;
    private final CourseRepository courseRepository;
    private final CourseBlockRepository courseBlockRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final CourseRatingRepository courseRatingRepository;
    private final TestResultRepository testResultRepository;
    private final PlacementTestResultRepository placementTestResultRepository;
    private final PlacementTopicResultRepository placementTopicResultRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<TeacherRequest> getAllTeacherRequests() {
        return teacherRequestRepository.findAll();
    }

    public List<TeacherRequest> getPendingTeacherRequests() {
        return teacherRequestRepository.findByStatus(TeacherRequestStatus.PENDING);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public ResponseEntity<?> getCourseDetails(Long courseId) {
        Course course = courseRepository.findById(courseId).orElse(null);

        if (course == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Курс не знайдено"));
        }

        Double averageRating = courseRatingRepository.findByCourse(course)
                .stream()
                .mapToInt(CourseRating::getRatingValue)
                .average()
                .orElse(0.0);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("course", course);
        response.put("averageRating", averageRating);

        return ResponseEntity.ok(response);
    }

    public ResponseEntity<?> getCourseBlocks(Long courseId) {
        Course course = courseRepository.findById(courseId).orElse(null);

        if (course == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Курс не знайдено"));
        }

        List<CourseBlockViewResponse> blocks = courseBlockRepository.findByCourseOrderByPositionAsc(course)
                .stream()
                .map(this::mapBlockToResponse)
                .toList();

        return ResponseEntity.ok(blocks);
    }

    public ResponseEntity<?> finishCourse(Long courseId) {
        Course course = courseRepository.findById(courseId).orElse(null);

        if (course == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Курс не знайдено"));
        }

        course.setStatus(CourseStatus.FINISHED);
        course.setFinishedAt(LocalDateTime.now());

        return ResponseEntity.ok(courseRepository.save(course));
    }

    public ResponseEntity<?> deleteCourseBlock(Long blockId) {
        CourseBlock block = courseBlockRepository.findById(blockId).orElse(null);

        if (block == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Блок не знайдено"));
        }

        deleteBlockWithRelatedData(block);

        return ResponseEntity.ok(Map.of("message", "Блок видалено"));
    }

    public ResponseEntity<?> approveTeacherRequest(Long requestId, Long adminId) {
        TeacherRequest request = teacherRequestRepository.findById(requestId).orElse(null);
        User admin = userRepository.findById(adminId).orElse(null);

        if (request == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Заявку не знайдено"));
        }

        if (admin == null || admin.getRole() != Role.ADMIN) {
            return ResponseEntity.badRequest().body(Map.of("message", "Адміністратора не знайдено"));
        }

        User teacher = request.getUser();
        teacher.setApproved(true);
        userRepository.save(teacher);

        teacherRequestRepository.delete(request);

        return ResponseEntity.ok(Map.of("message", "Заявку прийнято"));
    }

    public ResponseEntity<?> rejectTeacherRequest(Long requestId, Long adminId) {
        TeacherRequest request = teacherRequestRepository.findById(requestId).orElse(null);
        User admin = userRepository.findById(adminId).orElse(null);

        if (request == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Заявку не знайдено"));
        }

        if (admin == null || admin.getRole() != Role.ADMIN) {
            return ResponseEntity.badRequest().body(Map.of("message", "Адміністратора не знайдено"));
        }

        User teacher = request.getUser();
        teacher.setApproved(false);
        userRepository.save(teacher);

        teacherRequestRepository.delete(request);

        return ResponseEntity.ok(Map.of("message", "Заявку відхилено"));
    }

    public ResponseEntity<?> createAdmin(Map<String, String> request) {
        String name = request.get("name");
        String email = request.get("email");
        String password = request.get("password");

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email є обов'язковим"));
        }

        if (password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Пароль є обов'язковим"));
        }

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Користувач з таким email вже існує"));
        }

        User admin = User.builder()
                .name(name)
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .role(Role.ADMIN)
                .approved(true)
                .createdAt(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(userRepository.save(admin));
    }

    public ResponseEntity<?> deleteUser(Long userId) {
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Користувача не знайдено"));
        }

        if (user.getRole() == Role.ADMIN) {
            return ResponseEntity.badRequest().body(Map.of("message", "Адміністратора не можна видалити"));
        }

        deleteUserWithRelatedData(user);

        return ResponseEntity.ok(Map.of("message", "Користувача видалено"));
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

    private void deleteUserWithRelatedData(User user) {
        if (user.getRole() == Role.TEACHER) {
            List<Course> teacherCourses = courseRepository.findByTeacher(user);

            for (Course course : teacherCourses) {
                deleteCourseWithRelatedData(course);
            }
        }

        teacherRequestRepository.findByUser(user)
                .forEach(teacherRequestRepository::delete);

        subscriptionRepository.findByUser(user)
                .forEach(subscriptionRepository::delete);

        courseRatingRepository.findAll().stream()
                .filter(rating -> rating.getUser() != null && rating.getUser().getId().equals(user.getId()))
                .forEach(courseRatingRepository::delete);

        testResultRepository.findByUser(user)
                .forEach(testResultRepository::delete);

        List<PlacementTestResult> placementResults =
                placementTestResultRepository.findByUserOrderByCompletedAtDesc(user);

        for (PlacementTestResult result : placementResults) {
            placementTopicResultRepository.findByPlacementTestResult(result)
                    .forEach(placementTopicResultRepository::delete);

            placementTestResultRepository.delete(result);
        }

        userRepository.delete(user);
    }

    private void deleteCourseWithRelatedData(Course course) {
        subscriptionRepository.findByCourse(course)
                .forEach(subscriptionRepository::delete);

        courseRatingRepository.findByCourse(course)
                .forEach(courseRatingRepository::delete);

        List<CourseBlock> blocks = courseBlockRepository.findByCourseOrderByPositionAsc(course);

        for (CourseBlock block : blocks) {
            deleteBlockWithRelatedData(block);
        }

        courseRepository.delete(course);
    }

    private void deleteBlockWithRelatedData(CourseBlock block) {
        testResultRepository.findByCourseBlock(block)
                .forEach(testResultRepository::delete);

        List<Question> questions = questionRepository.findByCourseBlock(block);

        for (Question question : questions) {
            answerOptionRepository.findByQuestion(question)
                    .forEach(answerOptionRepository::delete);

            questionRepository.delete(question);
        }

        courseBlockRepository.delete(block);
    }
}
