package dev.researchtask.api;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestController
@RequestMapping("/api/tasks")
class TaskController {
    private final TaskService service;

    TaskController(TaskService service) {
        this.service = service;
    }

    @GetMapping
    TaskPage list(@RequestParam(required = false) Status status,
                  @RequestParam(defaultValue = "0") int page,
                  @RequestParam(defaultValue = "20") int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(BAD_REQUEST, "Use page >= 0 and size between 1 and 100");
        }
        Page<TaskView> result = service.list(status, PageRequest.of(page, size, Sort.by("id").descending()));
        return new TaskPage(result.getContent(), page, size, result.getTotalElements(), result.getTotalPages());
    }

    @GetMapping("/{id}")
    TaskView get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    ResponseEntity<TaskView> create(@Valid @RequestBody TaskRequest request) {
        TaskView task = service.create(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(task.id()).toUri();
        return ResponseEntity.created(location).body(task);
    }

    @PutMapping("/{id}")
    TaskView replace(@PathVariable long id, @Valid @RequestBody TaskRequest request) {
        return service.replace(id, request);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    record TaskPage(List<TaskView> items, int page, int size, long totalItems, int totalPages) {}
}
