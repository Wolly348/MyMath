package org.nagurnyi.mymath.service;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.LoginRequest;
import org.nagurnyi.mymath.dto.RegisterRequest;
import org.nagurnyi.mymath.entity.Role;
import org.nagurnyi.mymath.entity.TeacherRequest;
import org.nagurnyi.mymath.entity.TeacherRequestStatus;
import org.nagurnyi.mymath.entity.User;
import org.nagurnyi.mymath.repository.TeacherRequestRepository;
import org.nagurnyi.mymath.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TeacherRequestRepository teacherRequestRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public ResponseEntity<?> register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Користувач з таким email вже існує"));
        }

        Role role = request.getRole() == null ? Role.STUDENT : request.getRole();

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .approved(role != Role.TEACHER)
                .createdAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);

        if (role == Role.TEACHER) {
            TeacherRequest teacherRequest = TeacherRequest.builder()
                    .user(savedUser)
                    .status(TeacherRequestStatus.PENDING)
                    .createdAt(LocalDateTime.now())
                    .build();

            teacherRequestRepository.save(teacherRequest);
        }

        return ResponseEntity.ok(savedUser);
    }

    public ResponseEntity<?> login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail()).orElse(null);

        if (user == null || !isPasswordCorrect(request.getPassword(), user)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Невірний email або пароль"));
        }

        if (user.getRole() == Role.TEACHER && !user.isApproved()) {
            boolean hasPendingRequest = teacherRequestRepository
                    .findByUserAndStatus(user, TeacherRequestStatus.PENDING)
                    .isPresent();

            if (hasPendingRequest) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "Заявка викладача ще очікує розгляду",
                        "reason", "TEACHER_PENDING",
                        "email", user.getEmail()
                ));
            }

            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Заявку викладача було відхилено",
                    "reason", "TEACHER_REJECTED",
                    "email", user.getEmail()
            ));
        }

        return ResponseEntity.ok(user);
    }

    public ResponseEntity<?> reapplyTeacherRequest(Map<String, String> request) {
        String email = request.get("email");

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null || user.getRole() != Role.TEACHER) {
            return ResponseEntity.badRequest().body(Map.of("message", "Користувача-викладача не знайдено"));
        }

        if (user.isApproved()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Викладача вже підтверджено"));
        }

        boolean hasPendingRequest = teacherRequestRepository
                .findByUserAndStatus(user, TeacherRequestStatus.PENDING)
                .isPresent();

        if (hasPendingRequest) {
            return ResponseEntity.badRequest().body(Map.of("message", "Заявка вже очікує розгляду"));
        }

        TeacherRequest teacherRequest = TeacherRequest.builder()
                .user(user)
                .status(TeacherRequestStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        teacherRequestRepository.save(teacherRequest);

        return ResponseEntity.ok(Map.of("message", "Заявку викладача повторно подано"));
    }

    private boolean isPasswordCorrect(String rawPassword, User user) {
        String storedPassword = user.getPasswordHash();

        if (storedPassword == null) {
            return false;
        }

        if (storedPassword.startsWith("$2a$") ||
                storedPassword.startsWith("$2b$") ||
                storedPassword.startsWith("$2y$")) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }

        // Временная совместимость со старыми тестовыми пользователями,
        // у которых пароль был сохранён обычным текстом.
        if (storedPassword.equals(rawPassword)) {
            user.setPasswordHash(passwordEncoder.encode(rawPassword));
            userRepository.save(user);
            return true;
        }

        return false;
    }

    public ResponseEntity<?> deleteUnapprovedTeacherAccount(String email) {
        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null || user.getRole() != Role.TEACHER) {
            return ResponseEntity.badRequest().body(Map.of("message", "Користувача-викладача не знайдено"));
        }

        if (user.isApproved()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Підтверджений викладач не може видалити профіль на цій сторінці"));
        }

        teacherRequestRepository.findByUser(user)
                .forEach(teacherRequestRepository::delete);

        userRepository.delete(user);

        return ResponseEntity.ok(Map.of("message", "Профіль викладача видалено"));
    }
}
