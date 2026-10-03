package taskmanager.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class Task {

    private final UUID id;
    private String title;
    private String description;
    private Priority priority;
    private LocalDate dueDate;
    private boolean completed;
    private final LocalDateTime createdAt;

    public Task(String title,
                String description,
                Priority priority,
                LocalDate dueDate) {

        this(
                UUID.randomUUID(),
                title,
                description,
                priority,
                dueDate,
                false,
                LocalDateTime.now()
        );
    }

    public Task(UUID id,
                String title,
                String description,
                Priority priority,
                LocalDate dueDate,
                boolean completed,
                LocalDateTime createdAt) {

        this.id = id;

        this.title = title;

        this.description =
                description == null ? "" : description;

        this.priority =
                priority == null ? Priority.MEDIUM : priority;

        this.dueDate = dueDate;

        this.completed = completed;

        this.createdAt =
                createdAt == null
                        ? LocalDateTime.now()
                        : createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description =
                description == null ? "" : description;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority =
                priority == null
                        ? Priority.MEDIUM
                        : priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isOverdue() {

        return !completed
                && dueDate != null
                && dueDate.isBefore(LocalDate.now());
    }
}
