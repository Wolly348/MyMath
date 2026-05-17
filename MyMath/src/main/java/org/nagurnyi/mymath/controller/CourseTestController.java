package org.nagurnyi.mymath.controller;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.CourseTestAnswerRequest;
import org.nagurnyi.mymath.dto.CourseTestSubmitRequest;
import org.nagurnyi.mymath.entity.*;
import org.nagurnyi.mymath.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/course-tests")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CourseTestController {

    private final UserRepository userRepository;
    private final CourseBlockRepository courseBlockRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final TestResultRepository testResultRepository;

    @PostMapping("/submit")
    public ResponseEntity<?> submitCourseTest(@RequestBody CourseTestSubmitRequest request) {
        User user = userRepository.findById(request.getUserId()).orElse(null);
        CourseBlock block = courseBlockRepository.findById(request.getCourseBlockId()).orElse(null);

        if (user == null || user.getRole() != Role.STUDENT) {
            return ResponseEntity.badRequest().body(Map.of("message", "Учня не знайдено"));
        }

        if (block == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Блок курсу не знайдено"));
        }

        if (block.getBlockType() != BlockType.TEST) {
            return ResponseEntity.badRequest().body(Map.of("message", "Обраний блок не є тестовим"));
        }

        int total = request.getAnswers() == null ? 0 : request.getAnswers().size();
        int correct = 0;

        if (request.getAnswers() != null) {
            for (CourseTestAnswerRequest answerRequest : request.getAnswers()) {
                Question question = questionRepository.findById(answerRequest.getQuestionId()).orElse(null);
                AnswerOption selectedOption = answerOptionRepository.findById(answerRequest.getSelectedAnswerOptionId()).orElse(null);

                if (question == null || selectedOption == null) {
                    continue;
                }

                if (!selectedOption.getQuestion().getId().equals(question.getId())) {
                    continue;
                }

                if (Boolean.TRUE.equals(selectedOption.getIsCorrect())) {
                    correct++;
                }
            }
        }

        int score = total == 0 ? 0 : correct * 100 / total;

        TestResult result = TestResult.builder()
                .user(user)
                .courseBlock(block)
                .score(score)
                .completedAt(LocalDateTime.now())
                .build();

        TestResult savedResult = testResultRepository.save(result);

        return ResponseEntity.ok(Map.of(
                "result", savedResult,
                "score", score,
                "correctAnswers", correct,
                "totalQuestions", total
        ));
    }

    @GetMapping("/results/user/{userId}")
    public ResponseEntity<?> getUserTestResults(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Користувача не знайдено"));
        }

        return ResponseEntity.ok(testResultRepository.findByUser(user));
    }

    @GetMapping("/results/user/{userId}/block/{blockId}")
    public ResponseEntity<?> getUserBlockResults(
            @PathVariable Long userId,
            @PathVariable Long blockId
    ) {
        User user = userRepository.findById(userId).orElse(null);
        CourseBlock block = courseBlockRepository.findById(blockId).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Користувача не знайдено"));
        }

        if (block == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Блок курсу не знайдено"));
        }

        return ResponseEntity.ok(testResultRepository.findByUserAndCourseBlock(user, block));
    }
}
