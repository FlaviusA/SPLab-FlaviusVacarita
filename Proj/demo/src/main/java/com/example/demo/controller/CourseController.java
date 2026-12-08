package com.example.demo.controller;

import com.example.demo.model.Chapter;
import com.example.demo.model.Course;
import com.example.demo.repository.ChapterRepository;
import com.example.demo.repository.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseRepository courseRepository;
    private final ChapterRepository chapterRepository;

    public CourseController(CourseRepository courseRepository, ChapterRepository chapterRepository) {
        this.courseRepository = courseRepository;
        this.chapterRepository = chapterRepository;
    }

    @GetMapping
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @GetMapping("/{courseId}")
    public Course getCourse(@PathVariable Long courseId) {
        return findCourse(courseId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Course addCourse(@RequestBody Course course) {
        course.setId(null);
        course.getChapters().clear();
        return courseRepository.save(course);
    }

    @PostMapping("/{courseId}/chapters")
    @ResponseStatus(HttpStatus.CREATED)
    public Chapter addChapter(@PathVariable Long courseId, @RequestBody Chapter chapter) {
        chapter.setId(null);
        chapter.getTopics().clear();
        chapter.setCourse(findCourse(courseId));
        return chapterRepository.save(chapter);
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course " + id + " not found"));
    }
}
