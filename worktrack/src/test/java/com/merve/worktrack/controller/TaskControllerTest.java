
package com.merve.worktrack.controller;

import com.merve.worktrack.controller.TaskController;
import com.merve.worktrack.model.Task;
import com.merve.worktrack.service.TaskService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    // TEST 1: Görev listesi başarıyla getiriliyor mu?
    @Test
    void getAllTasks_ShouldReturnTasks() throws Exception {

        // Arrange
        Task task = new Task(
                1L, "Rapor hazırla", "Aylık rapor", "PENDING"
        );

        when(taskService.getAllTasks())
                .thenReturn(List.of(task));

        // Act & Assert
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title")
                        .value("Rapor hazırla"));

        verify(taskService).getAllTasks();
    }

    // TEST 2: ID ile görev getiriliyor mu?
    @Test
    void getTaskById_ShouldReturnTask() throws Exception {

        // Arrange
        Task task = new Task(
                1L, "Rapor hazırla", "Aylık rapor", "PENDING"
        );

        when(taskService.getTaskById(1L))
                .thenReturn(task);

        // Act & Assert
        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title")
                        .value("Rapor hazırla"));

        verify(taskService).getTaskById(1L);
    }

    // TEST 3: Görev oluşturma başarılı mı?
    @Test
    void createTask_ShouldReturnCreatedTask() throws Exception {

        // Arrange
        Task createdTask = new Task(
                1L, "Rapor hazırla", "Aylık rapor", "PENDING"
        );

        when(taskService.createTask(any(Task.class)))
                .thenReturn(createdTask);

        // Act & Assert
        mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "Rapor hazırla",
                                  "description": "Aylık rapor",
                                  "status": "PENDING"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title")
                        .value("Rapor hazırla"));

        verify(taskService).createTask(any(Task.class));
    }

    // TEST 4: Geçersiz görev isteği reddediliyor mu?
    @Test
    void createTask_ShouldReturnBadRequest_WhenTitleIsBlank()
            throws Exception {

        // Act & Assert
        mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "",
                                  "description": "Aylık rapor",
                                  "status": "PENDING"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").exists());

        verify(taskService, never())
                .createTask(any(Task.class));
    }
}
