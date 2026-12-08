package com.example.demo.controller;

import com.example.demo.model.Chapter;
import com.example.demo.model.Topic;
import com.example.demo.repository.ChapterRepository;
import com.example.demo.repository.TopicRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/chapters")
public class ChapterController {

    private final ChapterRepository chapterRepository;
    private final TopicRepository topicRepository;

    public ChapterController(ChapterRepository chapterRepository, TopicRepository topicRepository) {
        this.chapterRepository = chapterRepository;
        this.topicRepository = topicRepository;
    }

    @GetMapping("/{chapterId}")
    public Chapter getChapter(@PathVariable Long chapterId) {
        return findChapter(chapterId);
    }

    @GetMapping("/topics/{topicId}")
    public Topic getTopic(@PathVariable Long topicId) {
        return topicRepository.findById(topicId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic " + topicId + " not found"));
    }

    @PostMapping("/{chapterId}/topics")
    @ResponseStatus(HttpStatus.CREATED)
    public Topic addTopic(@PathVariable Long chapterId, @RequestBody Topic topic) {
        if (topic.getDifficulty() < 1 || topic.getDifficulty() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Difficulty must be between 1 and 5");
        }
        if (topic.getStudyMinutes() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Study minutes cannot be negative");
        }
        topic.setId(null);
        topic.setChapter(findChapter(chapterId));
        return topicRepository.save(topic);
    }

    private Chapter findChapter(Long id) {
        return chapterRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chapter " + id + " not found"));
    }
}
