package org.nagurnyi.mymath.controller;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.PlacementAnswerRequest;
import org.nagurnyi.mymath.dto.PlacementTestSubmitRequest;
import org.nagurnyi.mymath.entity.*;
import org.nagurnyi.mymath.repository.*;
import org.nagurnyi.mymath.service.PlacementRecommendationService;
import org.nagurnyi.mymath.service.PlacementTestService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/placement-tests")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PlacementTestController {

    private final UserRepository userRepository;
    private final PlacementQuestionRepository placementQuestionRepository;
    private final PlacementAnswerOptionRepository placementAnswerOptionRepository;
    private final PlacementTestResultRepository placementTestResultRepository;
    private final PlacementTopicResultRepository placementTopicResultRepository;
    private final PlacementTestService placementTestService;
    private final CourseRepository courseRepository;
    private final PlacementRecommendationService placementRecommendationService;

    @GetMapping("/questions")
    public ResponseEntity<?> getQuestions(
            @RequestParam Integer gradeLevel,
            @RequestParam Difficulty difficulty
    ) {
        return placementTestService.generateTest(gradeLevel, difficulty);
    }

    @GetMapping("/questions/{questionId}/options")
    public ResponseEntity<?> getPlacementQuestionOptions(@PathVariable Long questionId) {
        PlacementQuestion question = placementQuestionRepository.findById(questionId).orElse(null);

        if (question == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Питання не знайдено"));
        }

        return ResponseEntity.ok(placementAnswerOptionRepository.findByPlacementQuestion(question));
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitPlacementTest(@RequestBody PlacementTestSubmitRequest request) {
        User user = userRepository.findById(request.getUserId()).orElse(null);

        if (user == null || user.getRole() != Role.STUDENT) {
            return ResponseEntity.badRequest().body(Map.of("message", "Учня не знайдено"));
        }

        int totalQuestions = request.getAnswers() == null ? 0 : request.getAnswers().size();
        int correctAnswers = 0;

        Map<Topic, Integer> totalByTopic = new HashMap<>();
        Map<Topic, Integer> correctByTopic = new HashMap<>();

        if (request.getAnswers() != null) {
            for (PlacementAnswerRequest answerRequest : request.getAnswers()) {
                PlacementQuestion question = placementQuestionRepository
                        .findById(answerRequest.getPlacementQuestionId())
                        .orElse(null);

                PlacementAnswerOption selectedOption = placementAnswerOptionRepository
                        .findById(answerRequest.getSelectedAnswerOptionId())
                        .orElse(null);

                if (question == null || selectedOption == null) {
                    continue;
                }

                if (!selectedOption.getPlacementQuestion().getId().equals(question.getId())) {
                    continue;
                }

                Topic topic = question.getTopic();

                totalByTopic.put(topic, totalByTopic.getOrDefault(topic, 0) + 1);

                if (Boolean.TRUE.equals(selectedOption.getIsCorrect())) {
                    correctAnswers++;
                    correctByTopic.put(topic, correctByTopic.getOrDefault(topic, 0) + 1);
                }
            }
        }

        int score = totalQuestions == 0 ? 0 : correctAnswers * 100 / totalQuestions;

        if (score == 100 && totalQuestions > 0) {
            PlacementTestResult placementResult = PlacementTestResult.builder()
                    .user(user)
                    .difficulty(request.getDifficulty())
                    .gradeLevel(request.getGradeLevel())
                    .score(score)
                    .recommendedTopic(null)
                    .completedAt(LocalDateTime.now())
                    .build();

            PlacementTestResult savedPlacementResult = placementTestResultRepository.save(placementResult);

            for (Topic topic : totalByTopic.keySet()) {
                int topicTotal = totalByTopic.getOrDefault(topic, 0);
                int topicCorrect = correctByTopic.getOrDefault(topic, 0);
                int topicScore = topicTotal == 0 ? 0 : topicCorrect * 100 / topicTotal;

                PlacementTopicResult topicResult = PlacementTopicResult.builder()
                        .placementTestResult(savedPlacementResult)
                        .topic(topic)
                        .correctAnswers(topicCorrect)
                        .totalQuestions(topicTotal)
                        .scorePercent(topicScore)
                        .build();

                placementTopicResultRepository.save(topicResult);
            }

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("perfectResult", true);
            response.put("message", "Ви пройшли вхідне тестування без помилок. Рекомендовані курси не потрібні.");
            response.put("placementTestResult", savedPlacementResult);
            response.put("score", score);
            response.put("correctAnswers", correctAnswers);
            response.put("totalQuestions", totalQuestions);
            response.put("recommendedTopic", null);
            response.put("recommendedCourses", List.of());

            return ResponseEntity.ok(response);
        }

        Topic recommendedTopic = placementRecommendationService.predictRecommendedTopic(
                request.getGradeLevel(),
                request.getDifficulty(),
                totalByTopic,
                correctByTopic
        );

        PlacementTestResult placementResult = PlacementTestResult.builder()
                .user(user)
                .difficulty(request.getDifficulty())
                .gradeLevel(request.getGradeLevel())
                .score(score)
                .recommendedTopic(recommendedTopic)
                .completedAt(LocalDateTime.now())
                .build();

        PlacementTestResult savedPlacementResult = placementTestResultRepository.save(placementResult);

        for (Topic topic : totalByTopic.keySet()) {
            int topicTotal = totalByTopic.getOrDefault(topic, 0);
            int topicCorrect = correctByTopic.getOrDefault(topic, 0);
            int topicScore = topicTotal == 0 ? 0 : topicCorrect * 100 / topicTotal;

            PlacementTopicResult topicResult = PlacementTopicResult.builder()
                    .placementTestResult(savedPlacementResult)
                    .topic(topic)
                    .correctAnswers(topicCorrect)
                    .totalQuestions(topicTotal)
                    .scorePercent(topicScore)
                    .build();

            placementTopicResultRepository.save(topicResult);
        }

        List<Course> recommendedCourses = findRecommendedCourses(
                recommendedTopic,
                request.getDifficulty()
        );

        return ResponseEntity.ok(buildRecommendationResponse(
                savedPlacementResult,
                score,
                correctAnswers,
                totalQuestions,
                recommendedTopic,
                recommendedCourses
        ));
    }

    @GetMapping("/latest-recommendations/user/{userId}")
    public ResponseEntity<?> getLatestRecommendations(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElse(null);

        if (user == null || user.getRole() != Role.STUDENT) {
            return ResponseEntity.badRequest().body(Map.of("message", "Учня не знайдено"));
        }

        List<PlacementTestResult> results = placementTestResultRepository.findByUserOrderByCompletedAtDesc(user);

        if (results.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "У вас ще немає результатів вхідного тестування"
            ));
        }

        PlacementTestResult latestResult = results.get(0);
        Topic recommendedTopic = latestResult.getRecommendedTopic();

        List<Course> recommendedCourses = findRecommendedCourses(
                recommendedTopic,
                latestResult.getDifficulty()
        );

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("placementTestResult", latestResult);
        response.put("score", latestResult.getScore());
        response.put("correctAnswers", null);
        response.put("totalQuestions", null);
        response.put("recommendedTopic", recommendedTopic);
        response.put("recommendedCourses", recommendedCourses);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/results/user/{userId}")
    public ResponseEntity<?> getUserPlacementResults(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Користувача не знайдено"));
        }

        return ResponseEntity.ok(placementTestResultRepository.findByUserOrderByCompletedAtDesc(user));
    }

    @GetMapping("/results/{resultId}/topics")
    public ResponseEntity<?> getPlacementTopicResults(@PathVariable Long resultId) {
        PlacementTestResult result = placementTestResultRepository.findById(resultId).orElse(null);

        if (result == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Результат тестування не знайдено"));
        }

        return ResponseEntity.ok(placementTopicResultRepository.findByPlacementTestResult(result));
    }

    private List<Course> findRecommendedCourses(Topic recommendedTopic, Difficulty difficulty) {
        if (recommendedTopic == null || difficulty == null) {
            return List.of();
        }

        return courseRepository.findByTopicAndDifficultyAndStatus(
                recommendedTopic,
                difficulty,
                CourseStatus.ACTIVE
        );
    }

    private Map<String, Object> buildRecommendationResponse(
            PlacementTestResult placementTestResult,
            Integer score,
            Integer correctAnswers,
            Integer totalQuestions,
            Topic recommendedTopic,
            List<Course> recommendedCourses
    ) {
        Map<String, Object> response = new LinkedHashMap<>();

        response.put("placementTestResult", placementTestResult);
        response.put("score", score);
        response.put("correctAnswers", correctAnswers);
        response.put("totalQuestions", totalQuestions);
        response.put("recommendedTopic", recommendedTopic);
        response.put("recommendedCourses", recommendedCourses);

        return response;
    }
}