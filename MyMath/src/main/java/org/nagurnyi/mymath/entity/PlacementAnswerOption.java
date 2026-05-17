package org.nagurnyi.mymath.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "placement_answer_options")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlacementAnswerOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 1000)
    private String optionText;

    private Boolean isCorrect;

    @ManyToOne
    @JoinColumn(name = "placement_question_id")
    private PlacementQuestion placementQuestion;
}
