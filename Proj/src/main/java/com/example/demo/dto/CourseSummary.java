package com.example.demo.dto;

import java.util.List;

public record CourseSummary(
        Long courseId,
        String courseName,
        int chapterCount,
        int topicCount,
        int totalStudyMinutes,
        double averageDifficulty,
        String hardestTopic,
        List<ChapterSummary> chapters
) {
}
