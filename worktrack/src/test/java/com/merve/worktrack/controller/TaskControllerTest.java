
package com.merve.worktrack.controller;

import com.merve.worktrack.model.Task;
import com.merve.worktrack.service.TaskService;
import com.merve.worktrack.service.JwtService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
@AutoConfigureMockMvc(addFilters = false)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    // TEST 1: Görev listesi başarıyla getiriliyor mu?
    @Test
    void getAllTasks_ShouldReturnTasks() throws Exception {

        Task task = new Task(
                1L, "Rapor hazırla", "Aylık rapor", "PENDING"
        );

        when(taskService.getAllTasks())
                .thenReturn(List.of(task));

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

        Task task = new Task(
                1L, "Rapor hazırla", "Aylık rapor", "PENDING"
        );

        when(taskService.getTaskById(1L))
                .thenReturn(task);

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

        Task createdTask = new Task(
                1L, "Rapor hazırla", "Aylık rapor", "PENDING"
        );

        when(taskService.createTask(any(Task.class)))
                .thenReturn(createdTask);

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

    // TEST 4: Boş başlıklı görev isteği reddediliyor mu?
    @Test
    void createTask_ShouldReturnBadRequest_WhenTitleIsBlank()
            throws Exception {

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
