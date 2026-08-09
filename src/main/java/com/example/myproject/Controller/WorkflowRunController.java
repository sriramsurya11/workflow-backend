package com.example.myproject.Controller;

import com.example.myproject.Model.WorkflowRun;
import com.example.myproject.Repostiory.TaskRunRepository;
import com.example.myproject.Repostiory.WorkflowRunRepository;
import com.example.myproject.Service.WorkflowExecutionService;
import com.example.myproject.dto.TaskRunResponseDTO;
import com.example.myproject.dto.WorkflowRunSummaryDTO;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@CrossOrigin(origins = {
        "http://localhost:3002",
        "https://workflow-frontend-self.vercel.app",
        "https://sriflow-dev.vercel.app"
})
@RestController
@RequestMapping("/api/workflow-runs")
public class WorkflowRunController {

    private final WorkflowRunRepository workflowRunRepo;
    private final TaskRunRepository taskRunRepo;
    private final WorkflowExecutionService executionService;

    public WorkflowRunController(
            WorkflowRunRepository workflowRunRepo,
            TaskRunRepository taskRunRepo,
            WorkflowExecutionService executionService) {

        this.workflowRunRepo = workflowRunRepo;
        this.taskRunRepo = taskRunRepo;
        this.executionService = executionService;
    }

    // =========================================================
    // CHECK WHETHER WORKFLOW RUN BELONGS TO LOGGED-IN USER
    // =========================================================
    private WorkflowRun getOwnedWorkflowRun(Long workflowRunId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        WorkflowRun workflowRun = workflowRunRepo.findById(workflowRunId)
                .orElseThrow(() ->
                        new RuntimeException("WorkflowRun not found"));

        String ownerUsername =
                workflowRun.getWorkflow()
                        .getOwner()
                        .getUsername();

        if (!ownerUsername.equals(username)) {
            throw new RuntimeException("WorkflowRun not found");
        }

        return workflowRun;
    }

    // =========================================================
    // GET SINGLE WORKFLOW RUN
    // =========================================================
    @GetMapping("/{workflowRunId}")
    public ResponseEntity<WorkflowRunSummaryDTO> getWorkflowRun(
            @PathVariable Long workflowRunId) {

        WorkflowRun run = getOwnedWorkflowRun(workflowRunId);

        WorkflowRunSummaryDTO response =
                new WorkflowRunSummaryDTO(
                        run.getId(),
                        run.getWorkflow().getId(),
                        run.getStatus().name(),
                        run.getStartedAt(),
                        run.getEndedAt()
                );

        return ResponseEntity.ok(response);
    }

    // =========================================================
    // GET ALL RUNS OF A WORKFLOW
    // =========================================================
    @GetMapping("/{workflowId}/runs")
    public List<WorkflowRunSummaryDTO> getAllRuns(
            @PathVariable Long workflowId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        // Check whether this workflow belongs to logged-in user
        boolean ownsWorkflow =
                workflowRunRepo
                        .existsByWorkflowIdAndWorkflowOwnerUsername(
                                workflowId,
                                username
                        );

        if (!ownsWorkflow) {
            throw new RuntimeException("Workflow not found");
        }

        // Get ALL runs of this workflow
        return workflowRunRepo
                .findByWorkflowIdOrderByStartedAtDesc(workflowId)
                .stream()
                .map(run -> new WorkflowRunSummaryDTO(
                        run.getId(),
                        run.getWorkflow().getId(),
                        run.getStatus().name(),
                        run.getStartedAt(),
                        run.getEndedAt()
                ))
                .toList();
    }

    // =========================================================
    // GET TASK RUNS OF A WORKFLOW RUN
    // =========================================================
    @GetMapping("/{workflowRunId}/task-runs")
    public List<TaskRunResponseDTO> getTaskRuns(
            @PathVariable Long workflowRunId) {

        // Check ownership first
        getOwnedWorkflowRun(workflowRunId);

        return taskRunRepo
                .findByWorkflowRunId(workflowRunId)
                .stream()
                .map(tr -> new TaskRunResponseDTO(
                        tr.getId(),
                        tr.getWorkflowRun().getId(),
                        tr.getTask().getId(),
                        tr.getTask().getName(),
                        tr.getStatus().name(),
                        tr.getStartedAt(),
                        tr.getEndedAt()
                ))
                .toList();
    }

    // =========================================================
    // GET WAITING MANUAL TASKS
    // =========================================================
    @GetMapping("/{workflowRunId}/waiting-task")
    public List<TaskRunResponseDTO> getWaitingManualTasks(
            @PathVariable Long workflowRunId) {

        // WorkflowExecutionService checks ownership
        return executionService
                .getWaitingManualTasks(workflowRunId)
                .stream()
                .map(tr -> new TaskRunResponseDTO(
                        tr.getId(),
                        tr.getWorkflowRun().getId(),
                        tr.getTask().getId(),
                        tr.getTask().getName(),
                        tr.getStatus().name(),
                        tr.getStartedAt(),
                        tr.getEndedAt()
                ))
                .toList();
    }
}