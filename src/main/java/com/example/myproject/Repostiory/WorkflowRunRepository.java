package com.example.myproject.Repostiory;

import java.util.Optional;
import com.example.myproject.Model.WorkflowRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkflowRunRepository
        extends JpaRepository<WorkflowRun, Long> {

    // Get all runs of a workflow
    List<WorkflowRun> findByWorkflowIdOrderByStartedAtDesc(
            Long workflowId
    );

    // Find a workflow run belonging to a specific user
    Optional<WorkflowRun> findByWorkflowIdAndWorkflowOwnerUsername(
            Long workflowId,
            String username
    );

    // Check whether the workflow belongs to the logged-in user
    boolean existsByWorkflowIdAndWorkflowOwnerUsername(
            Long workflowId,
            String username
    );

    // Delete all runs belonging to a workflow
    @Modifying
    @Query(
        value = "DELETE FROM workflow_run WHERE workflow_id = :workflowId",
        nativeQuery = true
    )
    void deleteByWorkflowIdNative(
            @Param("workflowId") Long workflowId
    );
}
