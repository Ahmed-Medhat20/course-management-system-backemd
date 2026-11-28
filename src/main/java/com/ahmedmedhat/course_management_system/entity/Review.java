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
@Table(name = "reviews", uniqueConstraints = {@UniqueConstraint(
        name = "uk_user_reiew", columnNames = {"user_id","course_id"})})
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer rating;

    @Column(length = 1000)
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    LocalDateTime createdAt;

    public String toString() {
        return "Review{" +
                "id=" + id +
                ", rating=" + rating +
                ", comment='" + comment + '\'' +
                ", studentId=" +
                (student != null ? student.getId() : null) +
                ", courseId=" +
                (course != null ? course.getId() : null) +
                ", createdAt=" + createdAt +
                '}';
    }

    @PrePersist
     void onCreate()
    {
        this.createdAt = LocalDateTime.now();
    }
}
