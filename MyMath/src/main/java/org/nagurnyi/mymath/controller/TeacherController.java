package org.nagurnyi.mymath.controller;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.CourseBlockRequest;
import org.nagurnyi.mymath.dto.CourseTestBlockRequest;
import org.nagurnyi.mymath.dto.CreateCourseRequest;
import org.nagurnyi.mymath.dto.TeacherCourseDetailsResponse;
import org.nagurnyi.mymath.service.TeacherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TeacherController {

    private final TeacherService teacherService;

    @GetMapping("/courses")
    public ResponseEntity<?> getTeacherCourses(@RequestParam Long teacherId) {
        return teacherService.getTeacherCourses(teacherId);
    }

    @PostMapping("/courses")
    public ResponseEntity<?> createCourse(@RequestBody CreateCourseRequest request) {
        return teacherService.createCourse(request);
    }

    @GetMapping("/courses/{courseId}")
    public ResponseEntity<?> getTeacherCourseDetails(
            @RequestParam Long teacherId,
            @PathVariable Long courseId
    ) {
        try {
            TeacherCourseDetailsResponse response = teacherService.getTeacherCourseDetails(teacherId, courseId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PatchMapping("/courses/{courseId}/finish")
    public ResponseEntity<?> finishCourse(
            @RequestParam Long teacherId,
            @PathVariable Long courseId
    ) {
        try {
            return ResponseEntity.ok(teacherService.finishCourse(teacherId, courseId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/courses/{courseId}/blocks")
    public ResponseEntity<?> getCourseBlocks(
            @RequestParam Long teacherId,
            @PathVariable Long courseId
    ) {
        try {
            return ResponseEntity.ok(teacherService.getCourseBlocks(teacherId, courseId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/course-blocks")
    public ResponseEntity<?> createCourseBlock(
            @RequestParam Long teacherId,
            @RequestBody CourseBlockRequest request
    ) {
        try {
            return ResponseEntity.ok(teacherService.createCourseBlock(teacherId, request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PatchMapping("/course-blocks/{blockId}")
    public ResponseEntity<?> updateCourseBlock(
            @RequestParam Long teacherId,
            @PathVariable Long blockId,
            @RequestBody CourseBlockRequest request
    ) {
        try {
            return ResponseEntity.ok(teacherService.updateCourseBlock(teacherId, blockId, request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/course-test-blocks")
    public ResponseEntity<?> createTestCourseBlock(
            @RequestParam Long teacherId,
            @RequestBody CourseTestBlockRequest request
    ) {
        try {
            return ResponseEntity.ok(teacherService.createTestCourseBlock(teacherId, request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PatchMapping("/course-test-blocks/{blockId}")
    public ResponseEntity<?> updateTestCourseBlock(
            @RequestParam Long teacherId,
            @PathVariable Long blockId,
            @RequestBody CourseTestBlockRequest request
    ) {
        try {
            return ResponseEntity.ok(teacherService.updateTestCourseBlock(teacherId, blockId, request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/course-blocks/{blockId}")
    public ResponseEntity<?> deleteCourseBlock(
            @RequestParam Long teacherId,
            @PathVariable Long blockId
    ) {
        try {
            teacherService.deleteCourseBlock(teacherId, blockId);
            return ResponseEntity.ok(Map.of("message", "Блок видалено"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}