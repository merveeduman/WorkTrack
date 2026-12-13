
package com.merve.worktrack.service;

import com.merve.worktrack.model.Task;
import com.merve.worktrack.model.User;

import com.merve.worktrack.repository.TaskRepository;
import com.merve.worktrack.repository.UserRepository;

import com.merve.worktrack.exception.ResourceNotFoundException;
import com.merve.worktrack.service.strategy.TaskFilterStrategy;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final List<TaskFilterStrategy> strategies;

    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository,
            List<TaskFilterStrategy> strategies) {

        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.strategies = strategies;
    }

    // 1. Giriş yapmış kullanıcıyı getir
    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new AccessDeniedException(
                    "Bu işlem için giriş yapmalısınız."
            );
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Kullanıcı bulunamadı: " + email
                        ));
    }

    // 2. Giriş yapmış kullanıcı ADMIN mi?
    private boolean isAdmin() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null &&
                authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority().equals("ROLE_ADMIN")
                        );
    }

    // 3. Görev üzerinde erişim izni var mı?
    private void checkTaskOwnership(Task task) {

        if (isAdmin()) {
            return;
        }

        User currentUser = getCurrentUser();

        if (task.getUser() == null ||
                !task.getUser().getId().equals(currentUser.getId())) {

            throw new AccessDeniedException(
                    "Bu göreve erişim yetkiniz yok."
            );
        }
    }

    // Bütün görevleri sayfalı getir
    @Transactional(readOnly = true)
    public Page<Task> getTasks(Pageable pageable) {

        if (isAdmin()) {
            return taskRepository.findAll(pageable);
        }

        User currentUser = getCurrentUser();

        return taskRepository.findByUser_Id(
                currentUser.getId(),
                pageable
        );
    }

    // Duruma göre görevleri getir
    @Transactional(readOnly = true)
    public Page<Task> getTasksByStatus(
            String status,
            Pageable pageable) {

        // Mevcut Strategy Pattern yapımızı koruyoruz
        TaskFilterStrategy strategy = strategies.stream()
                .filter(s -> s.supports(status))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Desteklenmeyen görev durumu: " + status
                        ));

        // ADMIN bütün görevleri filtreleyebilir
        if (isAdmin()) {
            return strategy.filter(pageable);
        }

        // USER yalnızca kendi görevlerini filtreleyebilir
        User currentUser = getCurrentUser();

        return taskRepository.findByStatusAndUser_Id(
                status,
                currentUser.getId(),
                pageable
        );
    }

    // Bütün görevleri getir
    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {

        if (isAdmin()) {
            return taskRepository.findAll();
        }

        User currentUser = getCurrentUser();

        return taskRepository.findByUser_Id(currentUser.getId());
    }

    // Yeni görev oluştur
    @Transactional
    public Task createTask(Task task) {

        User currentUser = getCurrentUser();

        // Görevin sahibi giriş yapan kullanıcı olacak
        task.setUser(currentUser);

        return taskRepository.save(task);
    }

    // ID ile görev getir
    @Transactional(readOnly = true)
    public Task getTaskById(Long id) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "ID: " + id + " olan görev bulunamadı."
                        ));

        checkTaskOwnership(task);

        return task;
    }

    // Görev güncelle
    @Transactional
    public Task updateTask(Long id, Task updatedTask) {

        Task existingTask = getTaskById(id);

        existingTask.setTitle(updatedTask.getTitle());
        existingTask.setDescription(updatedTask.getDescription());
        existingTask.setStatus(updatedTask.getStatus());

        return taskRepository.save(existingTask);
    }

    // Görev sil
    @Transactional
    public boolean deleteTask(Long id) {

        if (!taskRepository.existsById(id)) {
            return false;
        }

        Task task = getTaskById(id);

        taskRepository.delete(task);

        return true;
    }

    // Görevi başka kullanıcıya ata
    @Transactional
    public Task assignTaskToUser(Long taskId, Long userId) {

        // Bu işlem yalnızca ADMIN tarafından yapılabilir
        if (!isAdmin()) {
            throw new AccessDeniedException(
                    "Görev atama işlemi için ADMIN yetkisi gereklidir."
            );
        }

        Task task = getTaskById(taskId);

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Kullanıcı bulunamadı: " + userId
                        ));

        task.setUser(user);

        return taskRepository.save(task);
    }

    // Kullanıcının görevlerini getir
    @Transactional(readOnly = true)
    public List<Task> getTasksByUserId(Long userId) {

        User currentUser = getCurrentUser();

        // ADMIN bütün kullanıcıların görevlerini görebilir.
        // USER yalnızca kendi ID'sini sorgulayabilir.
        if (!isAdmin() && !currentUser.getId().equals(userId)) {

            throw new AccessDeniedException(
                    "Başka bir kullanıcının görevlerine erişemezsiniz."
            );
        }

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(
                    "Kullanıcı bulunamadı: " + userId
            );
        }

        return taskRepository.findByUser_Id(userId);
    }
}
