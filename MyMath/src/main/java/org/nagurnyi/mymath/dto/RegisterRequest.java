package org.nagurnyi.mymath.dto;

import lombok.Data;
import org.nagurnyi.mymath.entity.Role;

@Data
public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private Role role;
}
