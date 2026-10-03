package taskmanager.service;

import taskmanager.model.Task;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TaskManager {

    private final List<Task> tasks =
            new ArrayList<>();

    public void addTask(Task task) {

        if (task == null) {
            throw new IllegalArgumentException(
                    "Task cannot be null."
            );
        }

        tasks.add(task);
    }

    public boolean updateTask(Task updatedTask) {

        for (int i = 0; i < tasks.size(); i++) {

            if (tasks.get(i)
                    .getId()
                    .equals(updatedTask.getId())) {

                tasks.set(i, updatedTask);

                return true;
            }
        }

        return false;
    }

    public boolean deleteTask(UUID id) {

        return tasks.removeIf(
                task -> task.getId().equals(id)
        );
    }

    public boolean toggleCompleted(UUID id) {

        for (Task task : tasks) {

            if (task.getId().equals(id)) {

                task.setCompleted(
                        !task.isCompleted()
                );

                return true;
            }
        }

        return false;
    }

    public Task findById(UUID id) {

        for (Task task : tasks) {

            if (task.getId().equals(id)) {
                return task;
            }
        }

        return null;
    }

    public List<Task> getTasks() {

        return new ArrayList<>(tasks);
    }

    public void replaceAll(
            List<Task> loadedTasks) {

        tasks.clear();

        if (loadedTasks != null) {
            tasks.addAll(loadedTasks);
        }
    }

    public int getTotalCount() {

        return tasks.size();
    }

    public int getCompletedCount() {

        return (int) tasks
                .stream()
                .filter(Task::isCompleted)
                .count();
    }

    public int getActiveCount() {

        return getTotalCount()
                - getCompletedCount();
    }

    public int getOverdueCount() {

        return (int) tasks
                .stream()
                .filter(Task::isOverdue)
                .count();
    }
}