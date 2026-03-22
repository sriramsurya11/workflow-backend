package com.example.myproject.Repostiory;

import com.example.myproject.Model.TaskRun;
import com.example.myproject.Model.TaskRun.TaskRunStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface TaskRunRepository extends JpaRepository<TaskRun, Long> {

    //  Find a specific TaskRun for a workflow execution
    Optional<TaskRun> findByWorkflowRunIdAndTaskId(Long workflowRunId, Long taskId);

    //  Get all TaskRuns for a workflow execution
    List<TaskRun> findByWorkflowRunId(Long workflowRunId);

    //  Find tasks waiting for user action (MANUAL tasks)
    List<TaskRun> findByWorkflowRunIdAndStatus(
            Long workflowRunId,
            TaskRunStatus status
    );
    @Modifying
    @Query(value = "DELETE FROM task_run tr WHERE tr.workflow_run_id IN (SELECT id FROM workflow_run WHERE workflow_id = :workflowId)", nativeQuery = true)
    void deleteByWorkflowId(@Param("workflowId") Long workflowId);
    @Modifying
    @Query(value = "DELETE FROM task_run WHERE task_id = :taskId", nativeQuery = true)
    void deleteByTaskIdNative(@Param("taskId") Long taskId);

}
