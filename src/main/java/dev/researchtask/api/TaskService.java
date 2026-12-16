package dev.researchtask.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
class TaskService {
    private final TaskRepository repository;

    TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    Page<TaskView> list(Status status, Pageable page) {
        return (status == null ? repository.findAll(page) : repository.findByStatus(status, page))
            .map(Task::view);
    }

    @Transactional(readOnly = true)
    TaskView get(long id) {
        return requireTask(id).view();
    }

    @Transactional
    TaskView create(TaskRequest request) {
        Task task = new Task();
        task.update(request);
        return repository.save(task).view();
    }

    @Transactional
    TaskView replace(long id, TaskRequest request) {
        Task task = requireTask(id);
        task.update(request);
        return task.view();
    }

    @Transactional
    void delete(long id) {
        repository.delete(requireTask(id));
    }

    private Task requireTask(long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Task not found"));
    }
}
