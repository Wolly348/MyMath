package org.nagurnyi.mymath.repository;

import org.nagurnyi.mymath.entity.AnswerOption;
import org.nagurnyi.mymath.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnswerOptionRepository extends JpaRepository<AnswerOption, Long> {

    List<AnswerOption> findByQuestion(Question question);
}
