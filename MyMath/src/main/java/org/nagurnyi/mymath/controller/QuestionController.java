package org.nagurnyi.mymath.controller;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.AnswerOptionRequest;
import org.nagurnyi.mymath.dto.QuestionRequest;
import org.nagurnyi.mymath.entity.AnswerOption;
import org.nagurnyi.mymath.entity.CourseBlock;
import org.nagurnyi.mymath.entity.Question;
import org.nagurnyi.mymath.repository.AnswerOptionRepository;
import org.nagurnyi.mymath.repository.CourseBlockRepository;
import org.nagurnyi.mymath.repository.QuestionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class QuestionController {

    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final CourseBlockRepository courseBlockRepository;

    @GetMapping("/block/{blockId}")
    public ResponseEntity<?> getQuestionsByBlock(@PathVariable Long blockId) {
        CourseBlock block = courseBlockRepository.findById(blockId).orElse(null);

        if (block == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Блок курсу не знайдено"));
        }

        return ResponseEntity.ok(questionRepository.findByCourseBlock(block));
    }

    @PostMapping
    public ResponseEntity<?> createQuestion(@RequestBody QuestionRequest request) {
        CourseBlock block = courseBlockRepository.findById(request.getCourseBlockId()).orElse(null);

        if (block == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Блок курсу не знайдено"));
        }

        Question question = Question.builder()
                .courseBlock(block)
                .questionText(request.getQuestionText())
                .createdAt(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(questionRepository.save(question));
    }

    @GetMapping("/{questionId}/options")
    public ResponseEntity<?> getQuestionOptions(@PathVariable Long questionId) {
        Question question = questionRepository.findById(questionId).orElse(null);

        if (question == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Питання не знайдено"));
        }

        return ResponseEntity.ok(answerOptionRepository.findByQuestion(question));
    }

    @PostMapping("/options")
    public ResponseEntity<?> createAnswerOption(@RequestBody AnswerOptionRequest request) {
        Question question = questionRepository.findById(request.getQuestionId()).orElse(null);

        if (question == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Питання не знайдено"));
        }

        AnswerOption option = AnswerOption.builder()
                .question(question)
                .optionText(request.getOptionText())
                .isCorrect(request.getIsCorrect())
                .build();

        return ResponseEntity.ok(answerOptionRepository.save(option));
    }
}
