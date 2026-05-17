package org.nagurnyi.mymath.controller;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.CourseRequest;
import org.nagurnyi.mymath.entity.*;
import org.nagurnyi.mymath.repository.CourseRepository;
import org.nagurnyi.mymath.repository.TopicRepository;
import org.nagurnyi.mymath.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CourseController {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final TopicRepository topicRepository;

    @GetMapping
    public List<Course> getActiveCourses() {
        return courseRepository.findByStatus(CourseStatus.ACTIVE);
    }

    @GetMapping("/all")
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCourseById(@PathVariable Long id) {
        Course course = courseRepository.findById(id).orElse(null);

        if (course == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Курс не знайдено"));
        }

        return ResponseEntity.ok(course);
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<?> getTeacherCourses(@PathVariable Long teacherId) {
        User teacher = userRepository.findById(teacherId).orElse(null);

        if (teacher == null || teacher.getRole() != Role.TEACHER) {
            return ResponseEntity.badRequest().body(Map.of("message", "Викладача не знайдено"));
        }

        return ResponseEntity.ok(courseRepository.findByTeacher(teacher));
    }

    @PostMapping
    public ResponseEntity<?> createCourse(@RequestBody CourseRequest request) {
        User teacher = userRepository.findById(request.getTeacherId()).orElse(null);
        Topic topic = topicRepository.findById(request.getTopicId()).orElse(null);

        if (teacher == null || teacher.getRole() != Role.TEACHER) {
            return ResponseEntity.badRequest().body(Map.of("message", "Курс може створити лише викладач"));
        }

        if (!teacher.isApproved()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Викладач ще не підтверджений адміністратором"));
        }

        if (topic == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Тему не знайдено"));
        }

        Course course = Course.builder()
                .teacher(teacher)
                .topic(topic)
                .difficulty(request.getDifficulty())
                .status(CourseStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(courseRepository.save(course));
    }

    @PutMapping("/{id}/finish")
    public ResponseEntity<?> finishCourse(@PathVariable Long id) {
        Course course = courseRepository.findById(id).orElse(null);

        if (course == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Курс не знайдено"));
        }

        course.setStatus(CourseStatus.FINISHED);
        course.setFinishedAt(LocalDateTime.now());

        return ResponseEntity.ok(courseRepository.save(course));
    }
}
