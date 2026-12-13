
package com.merve.worktrack.service.strategy;

import com.merve.worktrack.model.Task;
import com.merve.worktrack.repository.TaskRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class InProgressTaskStrategy implements TaskFilterStrategy {

    private final TaskRepository taskRepository;

    public InProgressTaskStrategy(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public boolean supports(String status) {
        return "IN_PROGRESS".equalsIgnoreCase(status);
    }

    @Override
    public Page<Task> filter(Pageable pageable) {
        return taskRepository.findByStatus("IN_PROGRESS", pageable);
    }
}
