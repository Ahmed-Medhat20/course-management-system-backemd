package com.ahmedmedhat.course_management_system.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "lesson_progress",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"user_id", "lesson_id"}
                )
        }
)
public class LessonProgress {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "user_id", nullable = false)
        private User user;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "lesson_id", nullable = false)
        private Lesson lesson;

        private boolean completed = false;

        private LocalDateTime completedAt;

}
