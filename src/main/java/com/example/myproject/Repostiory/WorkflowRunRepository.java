package com.example.myproject.Repostiory;
import java.util.Optional;
// import com.example.myproject.Model.TaskRun;
import com.example.myproject.Model.WorkflowRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkflowRunRepository extends JpaRepository<WorkflowRun, Long> {
    List<WorkflowRun> findByWorkflowIdOrderByStartedAtDesc(Long workflowId);
    Optional<WorkflowRun> findByWorkflowIdAndWorkflowOwnerUsername(
        Long workflowId,
        String username
);
    @Modifying
    @Query(value = "DELETE FROM workflow_run WHERE workflow_id = :workflowId", nativeQuery = true)
    void deleteByWorkflowIdNative(@Param("workflowId") Long workflowId);
}
