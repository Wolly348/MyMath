package org.nagurnyi.mymath.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "course_blocks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseBlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Enumerated(EnumType.STRING)
    private BlockType blockType;

    @Column(length = 10000)
    private String content;

    @Column(length = 1000000)
    private String imageData;

    private Integer position;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;
}
