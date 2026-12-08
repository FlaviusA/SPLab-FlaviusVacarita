package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(length = 2000)
    private String note;

    private String link;

    /** Difficulty from 1 (easy) to 5 (hard). */
    private int difficulty;

    private int studyMinutes;

    @JsonIgnore
    @ManyToOne(optional = false)
    private Chapter chapter;
}
