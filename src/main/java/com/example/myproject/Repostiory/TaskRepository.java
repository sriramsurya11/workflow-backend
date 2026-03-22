package com.example.myproject.Repostiory;

import com.example.myproject.Model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByWorkflowId(Long workflowId);
    Optional<Task> findByIdAndWorkflowId(Long taskId, Long workflowId);
    @Modifying
    @Query(value = "DELETE FROM task WHERE workflow_id = :workflowId", nativeQuery = true)
    void deleteByWorkflowIdNative(@Param("workflowId") Long workflowId);
    @Modifying
    @Query(value = "DELETE FROM task WHERE id = :taskId", nativeQuery = true)
    void deleteByIdNative(@Param("taskId") Long taskId);
}
