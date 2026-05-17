package org.nagurnyi.mymath.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "placement_topic_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlacementTopicResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer correctAnswers;

    private Integer totalQuestions;

    private Integer scorePercent;

    @ManyToOne
    @JoinColumn(name = "placement_test_result_id")
    private PlacementTestResult placementTestResult;

    @ManyToOne
    @JoinColumn(name = "topic_id")
    private Topic topic;
}
