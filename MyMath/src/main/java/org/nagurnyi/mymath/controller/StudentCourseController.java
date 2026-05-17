package org.nagurnyi.mymath.controller;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.AnswerOptionViewResponse;
import org.nagurnyi.mymath.dto.CourseBlockViewResponse;
import org.nagurnyi.mymath.dto.QuestionViewResponse;
import org.nagurnyi.mymath.entity.*;
import org.nagurnyi.mymath.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student-courses")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentCourseController {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final CourseBlockRepository courseBlockRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final CourseRatingRepository courseRatingRepository;

    @GetMapping("/{courseId}")
    public ResponseEntity<?> getStudentCourse(
            @PathVariable Long courseId,
            @RequestParam Long studentId
    ) {
        User student = userRepository.findById(studentId).orElse(null);
        Course course = courseRepository.findById(courseId).orElse(null);

        if (student == null || student.getRole() != Role.STUDENT) {
            return ResponseEntity.badRequest().body(Map.of("message", "Учня не знайдено"));
        }

        if (course == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Курс не знайдено"));
        }

        Subscription subscription = subscriptionRepository.findByUserAndCourse(student, course).orElse(null);

        if (subscription == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Ви не підписані на цей курс"));
        }

        Double averageRating = courseRatingRepository.findByCourse(course)
                .stream()
                .mapToInt(CourseRating::getRatingValue)
                .average()
                .orElse(0.0);

        Integer userRating = courseRatingRepository.findByUserAndCourse(student, course)
                .map(CourseRating::getRatingValue)
                .orElse(0);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("subscriptionId", subscription.getId());
        response.put("course", course);
        response.put("averageRating", averageRating);
        response.put("userRating", userRating);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{courseId}/blocks")
    public ResponseEntity<?> getStudentCourseBlocks(
            @PathVariable Long courseId,
            @RequestParam Long studentId
    ) {
        User student = userRepository.findById(studentId).orElse(null);
        Course course = courseRepository.findById(courseId).orElse(null);

        if (student == null || student.getRole() != Role.STUDENT) {
            return ResponseEntity.badRequest().body(Map.of("message", "Учня не знайдено"));
        }

        if (course == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Курс не знайдено"));
        }

        if (subscriptionRepository.findByUserAndCourse(student, course).isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Ви не підписані на цей курс"));
        }

        List<CourseBlockViewResponse> blocks = courseBlockRepository.findByCourseOrderByPositionAsc(course)
                .stream()
                .map(this::mapBlockToResponse)
                .toList();

        return ResponseEntity.ok(blocks);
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
