package org.nagurnyi.mymath.controller;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.CourseBlockRequest;
import org.nagurnyi.mymath.entity.Course;
import org.nagurnyi.mymath.entity.CourseBlock;
import org.nagurnyi.mymath.repository.CourseBlockRepository;
import org.nagurnyi.mymath.repository.CourseRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/blocks")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CourseBlockController {

    private final CourseBlockRepository courseBlockRepository;
    private final CourseRepository courseRepository;

    @GetMapping("/course/{courseId}")
    public ResponseEntity<?> getBlocksByCourse(@PathVariable Long courseId) {
        Course course = courseRepository.findById(courseId).orElse(null);

        if (course == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Курс не знайдено"));
        }

        return ResponseEntity.ok(courseBlockRepository.findByCourseOrderByPositionAsc(course));
    }

    @PostMapping
    public ResponseEntity<?> createBlock(@RequestBody CourseBlockRequest request) {
        Course course = courseRepository.findById(request.getCourseId()).orElse(null);

        if (course == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Курс не знайдено"));
        }

        CourseBlock block = CourseBlock.builder()
                .course(course)
                .title(request.getTitle())
                .blockType(request.getBlockType())
                .content(request.getContent())
                .position(request.getPosition())
                .build();

        return ResponseEntity.ok(courseBlockRepository.save(block));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBlock(@PathVariable Long id) {
        if (!courseBlockRepository.existsById(id)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Блок не знайдено"));
        }

        courseBlockRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Блок видалено"));
    }
}
