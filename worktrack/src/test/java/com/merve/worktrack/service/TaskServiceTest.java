package com.merve.worktrack.service;

import com.merve.worktrack.model.Task;
import com.merve.worktrack.model.User;
import com.merve.worktrack.repository.TaskRepository;
import com.merve.worktrack.repository.UserRepository;
import com.merve.worktrack.exception.ResourceNotFoundException;
import com.merve.worktrack.service.strategy.TaskFilterStrategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TaskFilterStrategy pendingStrategy;

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(
                taskRepository,
                userRepository,
                List.of(pendingStrategy)
        );
    }

    @Test
void createTask_ShouldSaveTask() {

    Task task = new Task(
            null,
            "Java öğren",
            "JUnit çalış",
            "PENDING"
    );

    when(taskRepository.save(task)).thenReturn(task);

    Task result = taskService.createTask(task);

    assertNotNull(result);
    assertEquals("Java öğren", result.getTitle());

    verify(taskRepository).save(task);
}
@Test
void getTaskById_ShouldReturnTask_WhenTaskExists() {

    Task task = new Task(
            1L,
            "Java",
            "Spring Boot",
            "PENDING"
    );

    when(taskRepository.findById(1L))
            .thenReturn(Optional.of(task));

    Task result = taskService.getTaskById(1L);

    assertEquals(1L, result.getId());
    assertEquals("Java", result.getTitle());
}
@Test
void getTaskById_ShouldThrowException_WhenTaskNotFound() {

    when(taskRepository.findById(999L))
            .thenReturn(Optional.empty());

    assertThrows(
            ResourceNotFoundException.class,
            () -> taskService.getTaskById(999L)
    );
}
@Test
void updateTask_ShouldUpdateExistingTask() {

    Task existingTask = new Task(
            1L,
            "Eski başlık",
            "Eski açıklama",
            "PENDING"
    );

    Task updatedTask = new Task(
            null,
            "Yeni başlık",
            "Yeni açıklama",
            "IN_PROGRESS"
    );

    when(taskRepository.findById(1L))
            .thenReturn(Optional.of(existingTask));

    when(taskRepository.save(existingTask))
            .thenReturn(existingTask);

    Task result = taskService.updateTask(1L, updatedTask);

    assertEquals("Yeni başlık", result.getTitle());
    assertEquals("Yeni açıklama", result.getDescription());
    assertEquals("IN_PROGRESS", result.getStatus());

    verify(taskRepository).save(existingTask);
}
@Test
void deleteTask_ShouldDeleteTask_WhenTaskExists() {

    when(taskRepository.existsById(1L)).thenReturn(true);

    boolean result = taskService.deleteTask(1L);

    assertTrue(result);

    verify(taskRepository).deleteById(1L);
}
@Test
void deleteTask_ShouldReturnFalse_WhenTaskNotExists() {

    when(taskRepository.existsById(999L)).thenReturn(false);

    boolean result = taskService.deleteTask(999L);

    assertFalse(result);

    verify(taskRepository, never()).deleteById(999L);
}
@Test
void assignTaskToUser_ShouldAssignUserToTask() {

    Task task = new Task(
            1L,
            "Java",
            "Spring",
            "PENDING"
    );

    User user = new User("Merve", "merve@example.com");
    when(taskRepository.save(task)).thenReturn(task);
    when(taskRepository.findById(1L))
            .thenReturn(Optional.of(task));

    when(userRepository.findById(1L))
            .thenReturn(Optional.of(user));

    Task result = taskService.assignTaskToUser(1L, 1L);

    assertNotNull(result.getUser());
    assertSame(user, result.getUser());
}
@Test
void getTasksByStatus_ShouldUsePendingStrategy() {

    Pageable pageable = PageRequest.of(0, 5);

    Task task = new Task(
            1L,
            "Java",
            "Spring",
            "PENDING"
    );

    Page<Task> expectedPage = new PageImpl<>(
            List.of(task),
            pageable,
            1
    );

    when(pendingStrategy.supports("PENDING"))
            .thenReturn(true);

    when(pendingStrategy.filter(pageable))
            .thenReturn(expectedPage);

    Page<Task> result = taskService.getTasksByStatus(
            "PENDING",
            pageable
    );

    assertEquals(1, result.getTotalElements());

    verify(pendingStrategy).filter(pageable);
}
}