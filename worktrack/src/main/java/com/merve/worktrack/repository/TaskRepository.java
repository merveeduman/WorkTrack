
package com.merve.worktrack.repository;

import com.merve.worktrack.dto.TaskSummaryDTO;
import com.merve.worktrack.model.Task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    // Kullanıcının görevleri
    List<Task> findByUser_Id(Long userId);

    // Kullanıcının görevleri - pagination
    Page<Task> findByUser_Id(Long userId, Pageable pageable);

    // Kullanıcının belirli durumdaki görevleri - pagination
    Page<Task> findByStatusAndUser_Id(
            String status,
            Long userId,
            Pageable pageable
    );

    @Query("SELECT t FROM Task t WHERE t.status = :status")
    Page<Task> findByStatus(
            @Param("status") String status,
            Pageable pageable
    );

    @Query("SELECT t FROM Task t WHERE t.status = :status")
    List<Task> findByStatus(@Param("status") String status);

    List<Task> findByStatusAndTitleContaining(
            String status,
            String title
    );

    @Query("""
        SELECT new com.merve.worktrack.dto.TaskSummaryDTO(
            t.title, t.status
        )
        FROM Task t
    """)
    List<TaskSummaryDTO> findTaskSummaries();

    @Query("""
        SELECT t
        FROM Task t
        JOIN t.user u
        WHERE u.name = :name
    """)
    List<Task> findTasksByUserName(@Param("name") String name);

    @Query(
        value = "SELECT * FROM task WHERE status = :status",
        countQuery = "SELECT COUNT(*) FROM task WHERE status = :status",
        nativeQuery = true
    )
    Page<Task> findByStatusNative(
            @Param("status") String status,
            Pageable pageable
    );
}
