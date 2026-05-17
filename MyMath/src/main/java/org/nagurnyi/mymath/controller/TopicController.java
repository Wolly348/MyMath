package org.nagurnyi.mymath.controller;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.entity.Topic;
import org.nagurnyi.mymath.repository.TopicRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TopicController {

    private final TopicRepository topicRepository;

    @GetMapping
    public List<Topic> getAllTopics() {
        return topicRepository.findAll();
    }

    @GetMapping("/grade/{gradeLevel}")
    public List<Topic> getTopicsByGrade(@PathVariable Integer gradeLevel) {
        return topicRepository.findByGradeLevelLessThanEqual(gradeLevel);
    }

    @PostMapping
    public Topic createTopic(@RequestBody Topic topic) {
        return topicRepository.save(topic);
    }
}
