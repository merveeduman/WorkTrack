
package com.merve.worktrack.service;

import com.merve.worktrack.exception.ResourceNotFoundException;
import com.merve.worktrack.model.Task;
import com.merve.worktrack.model.User;
import com.merve.worktrack.repository.TaskRepository;
import com.merve.worktrack.repository.UserRepository;
import com.merve.worktrack.service.strategy.TaskFilterStrategy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TaskFilterStrategy pendingStrategy;

    private TaskService taskService;

    private User currentUser;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(
                taskRepository,
                userRepository,
                List.of(pendingStrategy)
        );

        currentUser = new User("Merve", "merve@example.com");
        currentUser.setId(1L);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // Testlerde kullanıcı giriş yapmış gibi SecurityContext oluşturur.
    private void authenticateUser(String email, String role) {
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    private void mockCurrentUser() {
        when(userRepository.findByEmail("merve@example.com"))
                .thenReturn(Optional.of(currentUser));
    }

    @Test
    void createTask_ShouldSaveTask() {
        authenticateUser("merve@example.com", "USER");
        mockCurrentUser();

        Task task = new Task(
                null,
                "Learn Java",
                "Study JUnit",
                "PENDING"
        );

        when(taskRepository.save(task)).thenReturn(task);

        Task result = taskService.createTask(task);

        assertNotNull(result);
        assertEquals("Learn Java", result.getTitle());
        assertSame(currentUser, result.getUser());

        verify(taskRepository).save(task);
    }

    @Test
    void getTaskById_ShouldReturnTask_WhenTaskExists() {
        authenticateUser("merve@example.com", "USER");
        mockCurrentUser();

        Task task = new Task(
                1L,
                "Learn Java",
                "Study Spring Boot",
                "PENDING"
        );
        task.setUser(currentUser);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        Task result = taskService.getTaskById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Learn Java", result.getTitle());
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
        authenticateUser("merve@example.com", "USER");
        mockCurrentUser();

        Task existingTask = new Task(
                1L,
                "Old title",
                "Old description",
                "PENDING"
        );
        existingTask.setUser(currentUser);

        Task updatedTask = new Task(
                null,
                "New title",
                "New description",
                "IN_PROGRESS"
        );

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(existingTask));

        when(taskRepository.save(existingTask))
                .thenReturn(existingTask);

        Task result = taskService.updateTask(1L, updatedTask);

        assertEquals("New title", result.getTitle());
        assertEquals("New description", result.getDescription());
        assertEquals("IN_PROGRESS", result.getStatus());

        verify(taskRepository).save(existingTask);
    }

    @Test
    void deleteTask_ShouldDeleteTask_WhenTaskExists() {
        authenticateUser("merve@example.com", "USER");
        mockCurrentUser();

        Task task = new Task(
                1L,
                "Learn Java",
                "Study Spring",
                "PENDING"
        );
        task.setUser(currentUser);

        when(taskRepository.existsById(1L)).thenReturn(true);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        boolean result = taskService.deleteTask(1L);

        assertTrue(result);

        verify(taskRepository).delete(task);
    }

    @Test
    void deleteTask_ShouldReturnFalse_WhenTaskDoesNotExist() {
        when(taskRepository.existsById(999L)).thenReturn(false);

        boolean result = taskService.deleteTask(999L);

        assertFalse(result);

        verify(taskRepository, never()).delete(any(Task.class));
    }

    @Test
    void assignTaskToUser_ShouldAssignUserToTask() {
        authenticateUser("admin@example.com", "ADMIN");

        Task task = new Task(
                1L,
                "Learn Java",
                "Study Spring",
                "PENDING"
        );

        User assignedUser = new User(
                "Merve",
                "merve@example.com"
        );
        assignedUser.setId(1L);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(assignedUser));

        when(taskRepository.save(task)).thenReturn(task);

        Task result = taskService.assignTaskToUser(1L, 1L);

        assertNotNull(result.getUser());
        assertSame(assignedUser, result.getUser());

        verify(taskRepository).save(task);
    }

    @Test
    void getTasksByStatus_ShouldReturnOnlyCurrentUsersTasks() {
        authenticateUser("merve@example.com", "USER");
        mockCurrentUser();

        Pageable pageable = PageRequest.of(0, 5);

        Task task = new Task(
                1L,
                "Learn Java",
                "Study Spring",
                "PENDING"
        );
        task.setUser(currentUser);

        Page<Task> expectedPage =
                new PageImpl<>(List.of(task), pageable, 1);

        when(pendingStrategy.supports("PENDING"))
                .thenReturn(true);

        when(taskRepository.findByStatusAndUser_Id(
                "PENDING",
                currentUser.getId(),
                pageable
        )).thenReturn(expectedPage);

        Page<Task> result =
                taskService.getTasksByStatus("PENDING", pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Learn Java", result.getContent().get(0).getTitle());

        verify(taskRepository).findByStatusAndUser_Id(
                "PENDING",
                currentUser.getId(),
                pageable
        );

        verify(pendingStrategy, never()).filter(pageable);
    }
}
