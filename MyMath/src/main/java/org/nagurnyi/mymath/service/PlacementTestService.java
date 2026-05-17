package org.nagurnyi.mymath.service;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.PlacementAnswerOptionResponse;
import org.nagurnyi.mymath.dto.PlacementQuestionResponse;
import org.nagurnyi.mymath.entity.Difficulty;
import org.nagurnyi.mymath.entity.PlacementAnswerOption;
import org.nagurnyi.mymath.entity.PlacementQuestion;
import org.nagurnyi.mymath.repository.PlacementAnswerOptionRepository;
import org.nagurnyi.mymath.repository.PlacementQuestionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PlacementTestService {

    private final PlacementQuestionRepository placementQuestionRepository;
    private final PlacementAnswerOptionRepository placementAnswerOptionRepository;

    public ResponseEntity<?> generateTest(Integer gradeLevel, Difficulty difficulty) {
        if (gradeLevel == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Оберіть клас"));
        }

        if (gradeLevel < 7) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Вхідне тестування доступне тільки з 7 класу"
            ));
        }

        if (difficulty == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Оберіть рівень складності"));
        }

        List<PlacementQuestion> availableQuestions =
                placementQuestionRepository.findByGradeLevelLessThanEqualAndDifficulty(
                        gradeLevel,
                        difficulty
                );

        if (availableQuestions.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Питання для вибраних параметрів не знайдено"));
        }

        Collections.shuffle(availableQuestions);

        int questionCount = Math.max(1, (int) Math.ceil(availableQuestions.size() * 0.2));

        List<PlacementQuestion> selectedQuestions =
                availableQuestions.stream()
                        .limit(questionCount)
                        .toList();

        List<PlacementQuestionResponse> response = selectedQuestions.stream()
                .map(this::mapToResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    private PlacementQuestionResponse mapToResponse(PlacementQuestion question) {
        List<PlacementAnswerOption> options =
                placementAnswerOptionRepository.findByPlacementQuestion(question);

        Collections.shuffle(options);

        List<PlacementAnswerOptionResponse> optionResponses = options.stream()
                .map(option -> PlacementAnswerOptionResponse.builder()
                        .id(option.getId())
                        .optionText(option.getOptionText())
                        .build())
                .toList();

        return PlacementQuestionResponse.builder()
                .id(question.getId())
                .questionText(question.getQuestionText())
                .difficulty(question.getDifficulty())
                .gradeLevel(question.getGradeLevel())
                .topicName(question.getTopic().getName())
                .options(optionResponses)
                .build();
    }
}
