package org.nagurnyi.mymath.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "teacher_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TeacherRequestStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime processedAt;

    private Long processedByAdminId;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
