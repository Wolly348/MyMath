package org.nagurnyi.mymath.controller;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.SubscriptionRequest;
import org.nagurnyi.mymath.entity.*;
import org.nagurnyi.mymath.repository.CourseRepository;
import org.nagurnyi.mymath.repository.SubscriptionRepository;
import org.nagurnyi.mymath.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SubscriptionController {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @PostMapping
    public ResponseEntity<?> subscribe(@RequestBody SubscriptionRequest request) {
        User user = userRepository.findById(request.getUserId()).orElse(null);
        Course course = courseRepository.findById(request.getCourseId()).orElse(null);

        if (user == null || user.getRole() != Role.STUDENT) {
            return ResponseEntity.badRequest().body(Map.of("message", "Учня не знайдено"));
        }

        if (course == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Курс не знайдено"));
        }

        if (course.getStatus() != CourseStatus.ACTIVE) {
            return ResponseEntity.badRequest().body(Map.of("message", "Неможливо підписатися на завершений курс"));
        }

        if (subscriptionRepository.findByUserAndCourse(user, course).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Учень вже підписаний на цей курс"));
        }

        Subscription subscription = Subscription.builder()
                .user(user)
                .course(course)
                .createdAt(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(subscriptionRepository.save(subscription));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserSubscriptions(@PathVariable Long userId) {
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Користувача не знайдено"));
        }

        return ResponseEntity.ok(subscriptionRepository.findByUser(user));
    }

    @DeleteMapping("/{subscriptionId}")
    public ResponseEntity<?> unsubscribe(@PathVariable Long subscriptionId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId).orElse(null);

        if (subscription == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Підписку не знайдено"));
        }

        subscriptionRepository.delete(subscription);
        return ResponseEntity.ok(Map.of("message", "Підписку скасовано"));
    }
}
