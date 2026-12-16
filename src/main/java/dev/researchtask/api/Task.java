package dev.researchtask.api;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "research_tasks", indexes = @Index(name = "idx_task_status", columnList = "status"))
class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, length = 120)
    String title;

    @Column(length = 1000)
    String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    Status status;

    LocalDate dueDate;

    protected Task() {}

    void update(TaskRequest request) {
        title = request.title().strip();
        description = request.description() == null ? null : request.description().strip();
        status = request.status();
        dueDate = request.dueDate();
    }

    TaskView view() {
        return new TaskView(id, title, description, status, dueDate);
    }
}
