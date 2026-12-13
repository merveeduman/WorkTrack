
package com.merve.worktrack.controller;

import com.merve.worktrack.dto.CreateTaskRequest;
import com.merve.worktrack.dto.TaskResponse;
import com.merve.worktrack.model.Task;
import com.merve.worktrack.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // Entity -> DTO dönüşümü
    private TaskResponse mapToResponse(Task task) {

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUser() != null
                        ? task.getUser().getId()
                        : null
        );
    }

    @GetMapping("/page")
    public ResponseEntity<Page<TaskResponse>> getTasksWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        PageRequest pageable = PageRequest.of(
                page, size,
                Sort.by(sortDirection, sortBy)
        );

        Page<TaskResponse> result = taskService
                .getTasks(pageable)
                .map(this::mapToResponse);

        return ResponseEntity.ok(result);
    }

    
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks() {

        List<TaskResponse> tasks = taskService.getAllTasks()
                .stream()
                .map(this::mapToResponse)
                .toList();

        return ResponseEntity.ok(tasks);
    }

   
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody CreateTaskRequest request) {

        Task task = new Task(
                null,
                request.getTitle(),
                request.getDescription(),
                request.getStatus()
        );

        Task createdTask = taskService.createTask(task);

        return ResponseEntity
                .status(201)
                .body(mapToResponse(createdTask));
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody CreateTaskRequest request) {

        Task updatedTask = new Task(
                null,
                request.getTitle(),
                request.getDescription(),
                request.getStatus()
        );

        Task result = taskService.updateTask(id, updatedTask);

        return ResponseEntity.ok(mapToResponse(result));
    }

    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id) {

        boolean deleted = taskService.deleteTask(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(
            @PathVariable Long id) {

        Task task = taskService.getTaskById(id);

        return ResponseEntity.ok(mapToResponse(task));
    }

    
    @PutMapping("/{taskId}/assign/{userId}")
    public ResponseEntity<TaskResponse> assignTask(
            @PathVariable Long taskId,
            @PathVariable Long userId) {

        Task task = taskService.assignTaskToUser(taskId, userId);

        return ResponseEntity.ok(mapToResponse(task));
    }

    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TaskResponse>> getTasksByUser(
            @PathVariable Long userId) {

        List<TaskResponse> tasks = taskService
                .getTasksByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();

        return ResponseEntity.ok(tasks);
    }

    
    @GetMapping("/search")
    public ResponseEntity<Page<TaskResponse>> searchTasks(
            @RequestParam String status,
            Pageable pageable) {

        Page<TaskResponse> result = taskService
                .getTasksByStatus(status, pageable)
                .map(this::mapToResponse);

        return ResponseEntity.ok(result);
    }
}
