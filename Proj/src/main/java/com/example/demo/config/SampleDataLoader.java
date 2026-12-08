package com.example.demo.config;

import com.example.demo.model.Chapter;
import com.example.demo.model.Course;
import com.example.demo.model.Topic;
import com.example.demo.repository.CourseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Inserts one example course the first time the application starts (empty database).
 */
@Component
public class SampleDataLoader implements CommandLineRunner {

    private final CourseRepository courseRepository;

    public SampleDataLoader(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    public void run(String... args) {
        if (courseRepository.count() > 0) {
            return;
        }

        Course course = new Course();
        course.setName("Design Patterns");
        course.setDescription("Classic GoF design patterns in Java");

        Chapter creational = chapter(course, "Creational patterns");
        topic(creational, "Singleton", "One instance, global access point", 2, 30);
        topic(creational, "Builder", "Build complex objects step by step", 3, 45);

        Chapter structural = chapter(course, "Structural patterns");
        topic(structural, "Composite", "Tree structures of objects", 4, 60);
        topic(structural, "Proxy", "Placeholder that controls access to an object", 3, 40);

        Chapter behavioral = chapter(course, "Behavioral patterns");
        topic(behavioral, "Visitor", "Add operations without changing the classes", 5, 90);

        courseRepository.save(course);
    }

    private Chapter chapter(Course course, String title) {
        Chapter chapter = new Chapter();
        chapter.setTitle(title);
        chapter.setCourse(course);
        course.getChapters().add(chapter);
        return chapter;
    }

    private void topic(Chapter chapter, String name, String note, int difficulty, int minutes) {
        Topic topic = new Topic();
        topic.setName(name);
        topic.setNote(note);
        topic.setLink("https://refactoring.guru/design-patterns/" + name.toLowerCase());
        topic.setDifficulty(difficulty);
        topic.setStudyMinutes(minutes);
        topic.setChapter(chapter);
        chapter.getTopics().add(topic);
    }
}
