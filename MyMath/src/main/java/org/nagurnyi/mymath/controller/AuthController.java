package org.nagurnyi.mymath.controller;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.LoginRequest;
import org.nagurnyi.mymath.dto.RegisterRequest;
import org.nagurnyi.mymath.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/teacher-request/reapply")
    public ResponseEntity<?> reapplyTeacherRequest(@RequestBody Map<String, String> request) {
        return authService.reapplyTeacherRequest(request);
    }

    @DeleteMapping("/teacher-account")
    public ResponseEntity<?> deleteUnapprovedTeacherAccount(@RequestParam String email) {
        return authService.deleteUnapprovedTeacherAccount(email);
    }
}
