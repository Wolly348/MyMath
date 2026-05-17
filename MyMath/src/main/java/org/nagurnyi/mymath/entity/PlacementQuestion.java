package org.nagurnyi.mymath.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "placement_questions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlacementQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 1000)
    private String questionText;

    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    private Integer gradeLevel;

    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "topic_id")
    private Topic topic;
}
