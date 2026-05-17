package org.nagurnyi.mymath.controller;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.CourseRatingRequest;
import org.nagurnyi.mymath.entity.Course;
import org.nagurnyi.mymath.entity.CourseRating;
import org.nagurnyi.mymath.entity.Role;
import org.nagurnyi.mymath.entity.User;
import org.nagurnyi.mymath.repository.CourseRatingRepository;
import org.nagurnyi.mymath.repository.CourseRepository;
import org.nagurnyi.mymath.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CourseRatingController {

    private final CourseRatingRepository courseRatingRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @PostMapping
    public ResponseEntity<?> rateCourse(@RequestBody CourseRatingRequest request) {
        User user = userRepository.findById(request.getUserId()).orElse(null);
        Course course = courseRepository.findById(request.getCourseId()).orElse(null);

        if (user == null || user.getRole() != Role.STUDENT) {
            return ResponseEntity.badRequest().body(Map.of("message", "Учня не знайдено"));
        }

        if (course == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Курс не знайдено"));
        }

        if (request.getRatingValue() == null || request.getRatingValue() < 1 || request.getRatingValue() > 5) {
            return ResponseEntity.badRequest().body(Map.of("message", "Оцінка повинна бути від 1 до 5"));
        }

        CourseRating rating = courseRatingRepository.findByUserAndCourse(user, course)
                .orElse(CourseRating.builder()
                        .user(user)
                        .course(course)
                        .createdAt(LocalDateTime.now())
                        .build());

        rating.setRatingValue(request.getRatingValue());

        return ResponseEntity.ok(courseRatingRepository.save(rating));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<?> getCourseRatings(@PathVariable Long courseId) {
        Course course = courseRepository.findById(courseId).orElse(null);

        if (course == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Курс не знайдено"));
        }

        return ResponseEntity.ok(courseRatingRepository.findByCourse(course));
    }
}
