package com.example.demo.service;

import com.example.demo.dto.ChapterSummary;
import com.example.demo.dto.CourseSummary;
import com.example.demo.model.Chapter;
import com.example.demo.model.Course;
import com.example.demo.model.Topic;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class SummaryService {

    @Transactional(readOnly = true)
    public CourseSummary summarize(Course course) {
        List<Topic> topics = course.getChapters().stream()
                .flatMap(chapter -> chapter.getTopics().stream())
                .toList();

        String hardestTopic = topics.stream()
                .max(Comparator.comparingInt(Topic::getDifficulty))
                .map(Topic::getName)
                .orElse(null);

        List<ChapterSummary> chapters = course.getChapters().stream()
                .map(this::summarize)
                .toList();

        return new CourseSummary(
                course.getId(),
                course.getName(),
                course.getChapters().size(),
                topics.size(),
                totalMinutes(topics),
                averageDifficulty(topics),
                hardestTopic,
                chapters
        );
    }

    public ChapterSummary summarize(Chapter chapter) {
        List<Topic> topics = chapter.getTopics();
        return new ChapterSummary(
                chapter.getId(),
                chapter.getTitle(),
                topics.size(),
                totalMinutes(topics),
                averageDifficulty(topics)
        );
    }

    private int totalMinutes(List<Topic> topics) {
        return topics.stream().mapToInt(Topic::getStudyMinutes).sum();
    }

    private double averageDifficulty(List<Topic> topics) {
        double avg = topics.stream().mapToInt(Topic::getDifficulty).average().orElse(0);
        return Math.round(avg * 100) / 100.0;
    }
}
