package com.example.demo.dto;

public record ChapterSummary(
        Long chapterId,
        String title,
        int topicCount,
        int totalStudyMinutes,
        double averageDifficulty
) {
}
