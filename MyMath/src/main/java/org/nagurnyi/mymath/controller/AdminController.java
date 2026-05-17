package org.nagurnyi.mymath.controller;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.entity.Course;
import org.nagurnyi.mymath.entity.TeacherRequest;
import org.nagurnyi.mymath.entity.User;
import org.nagurnyi.mymath.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return adminService.getAllUsers();
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId) {
        return adminService.deleteUser(userId);
    }

    @PostMapping("/users/admin")
    public ResponseEntity<?> createAdmin(@RequestBody Map<String, String> request) {
        return adminService.createAdmin(request);
    }

    @GetMapping("/teacher-requests")
    public List<TeacherRequest> getTeacherRequests() {
        return adminService.getAllTeacherRequests();
    }

    @GetMapping("/teacher-requests/pending")
    public List<TeacherRequest> getPendingTeacherRequests() {
        return adminService.getPendingTeacherRequests();
    }

    @PutMapping("/teacher-requests/{requestId}/approve")
    public ResponseEntity<?> approveTeacherRequest(
            @PathVariable Long requestId,
            @RequestParam Long adminId
    ) {
        return adminService.approveTeacherRequest(requestId, adminId);
    }

    @PutMapping("/teacher-requests/{requestId}/reject")
    public ResponseEntity<?> rejectTeacherRequest(
            @PathVariable Long requestId,
            @RequestParam Long adminId
    ) {
        return adminService.rejectTeacherRequest(requestId, adminId);
    }

    @GetMapping("/courses")
    public List<Course> getAllCourses() {
        return adminService.getAllCourses();
    }

    @GetMapping("/courses/{courseId}")
    public ResponseEntity<?> getCourseDetails(@PathVariable Long courseId) {
        return adminService.getCourseDetails(courseId);
    }

    @GetMapping("/courses/{courseId}/blocks")
    public ResponseEntity<?> getCourseBlocks(@PathVariable Long courseId) {
        return adminService.getCourseBlocks(courseId);
    }

    @PutMapping("/courses/{courseId}/finish")
    public ResponseEntity<?> finishCourse(@PathVariable Long courseId) {
        return adminService.finishCourse(courseId);
    }

    @DeleteMapping("/course-blocks/{blockId}")
    public ResponseEntity<?> deleteCourseBlock(@PathVariable Long blockId) {
        return adminService.deleteCourseBlock(blockId);
    }
}
