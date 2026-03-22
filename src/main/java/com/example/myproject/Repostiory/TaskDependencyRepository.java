package com.example.myproject.Repostiory;

import com.example.myproject.Model.TaskDependency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskDependencyRepository
        extends JpaRepository<TaskDependency, Long> {

    List<TaskDependency> findByWorkflowId(Long workflowId);
    List<TaskDependency> findByWorkflowIdAndSourceTaskId(Long workflowId, Long sourceTaskId);
    List<TaskDependency> findByWorkflowIdAndTargetTaskId(Long workflowId, Long targetTaskId);

    @Modifying
    @Query(value = "DELETE FROM task_dependency WHERE workflow_id = :workflowId", nativeQuery = true)
    void deleteByWorkflowIdNative(@Param("workflowId") Long workflowId);

    @Modifying
    @Query(value = "DELETE FROM task_dependency WHERE source_task_id = :taskId OR target_task_id = :taskId", nativeQuery = true)
    void deleteByTaskIdNative(@Param("taskId") Long taskId);
}