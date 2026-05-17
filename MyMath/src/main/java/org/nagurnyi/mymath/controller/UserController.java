package org.nagurnyi.mymath.controller;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.dto.UserSettingsRequest;
import org.nagurnyi.mymath.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    @PutMapping("/settings")
    public ResponseEntity<?> updateSettings(@RequestBody UserSettingsRequest request) {
        return userService.updateSettings(request);
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<?> deleteOwnAccount(@PathVariable Long userId) {
        return userService.deleteOwnAccount(userId);
    }
}
