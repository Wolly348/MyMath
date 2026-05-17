package org.nagurnyi.mymath.service;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.UserSettingsRequest;
import org.nagurnyi.mymath.entity.*;
import org.nagurnyi.mymath.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final TeacherRequestRepository teacherRequestRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final CourseRatingRepository courseRatingRepository;
    private final TestResultRepository testResultRepository;
    private final PlacementTestResultRepository placementTestResultRepository;
    private final PlacementTopicResultRepository placementTopicResultRepository;
    private final CourseRepository courseRepository;
    private final CourseBlockRepository courseBlockRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public ResponseEntity<?> updateSettings(UserSettingsRequest request) {
        User user = userRepository.findById(request.getUserId()).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Користувача не знайдено"));
        }

        if (request.getName() != null && !request.getName().isBlank()) {
            user.setName(request.getName());
        }

        if (request.getEmail() != null
                && !request.getEmail().isBlank()
                && !request.getEmail().equals(user.getEmail())) {

            if (userRepository.existsByEmail(request.getEmail())) {
                return ResponseEntity.badRequest().body(Map.of("message", "Користувач з таким email вже існує"));
            }

            user.setEmail(request.getEmail());
        }

        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            if (request.getOldPassword() == null || request.getOldPassword().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Введіть поточний пароль"));
            }

            if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
                return ResponseEntity.badRequest().body(Map.of("message", "Поточний пароль введено неправильно"));
            }

            user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        }

        if (request.getAvatarData() != null) {
            user.setAvatarData(request.getAvatarData());
        }

        return ResponseEntity.ok(userRepository.save(user));
    }

    public ResponseEntity<?> deleteOwnAccount(Long userId) {
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Користувача не знайдено"));
        }

        deleteUserWithRelatedData(user);

        return ResponseEntity.ok(Map.of("message", "Акаунт видалено"));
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

        courseRepository.delete(course);
    }
}
