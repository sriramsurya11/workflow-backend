package com.example.myproject.Service;

import com.example.myproject.Model.*;
import com.example.myproject.Repostiory.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
public class WorkflowExecutionService {

    private final WorkflowRepository workflowRepo;
    private final TaskRepository taskRepo;
    private final WorkflowRunRepository workflowRunRepo;
    private final TaskRunRepository taskRunRepo;
    private final WorkflowGraphService graphService;

    public WorkflowExecutionService(
            WorkflowRepository workflowRepo,
            TaskRepository taskRepo,
            WorkflowRunRepository workflowRunRepo,
            TaskRunRepository taskRunRepo,
            WorkflowGraphService graphService
    ) {
        this.workflowRepo = workflowRepo;
        this.taskRepo = taskRepo;
        this.workflowRunRepo = workflowRunRepo;
        this.taskRunRepo = taskRunRepo;
        this.graphService = graphService;
    }

    // =====================================================
    // CHECK WHETHER LOGGED-IN USER OWNS THE WORKFLOW
    // =====================================================

    private Workflow getOwnedWorkflow(Long workflowId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        return workflowRepo
                .findByIdAndOwnerUsername(workflowId, username)
                .orElseThrow(() -> new RuntimeException("Workflow not found"));
    }


    // =====================================================
    // CHECK WHETHER LOGGED-IN USER OWNS THE WORKFLOW RUN
    // =====================================================

    public WorkflowRun getOwnedWorkflowRun(Long workflowRunId) {

        WorkflowRun workflowRun = workflowRunRepo
                .findById(workflowRunId)
                .orElseThrow(() -> new RuntimeException("WorkflowRun not found"));

        // Get the workflow attached to this run
        Long workflowId = workflowRun.getWorkflow().getId();

        // Verify ownership
        getOwnedWorkflow(workflowId);

        return workflowRun;
    }


    // =====================================================
    // GET ALL RUNS OF OWN WORKFLOW
    // =====================================================

    public List<WorkflowRun> getOwnedWorkflowRuns(Long workflowId) {

        // Verify ownership first
        getOwnedWorkflow(workflowId);

        return workflowRunRepo
                .findByWorkflowIdOrderByStartedAtDesc(workflowId);
    }


    // =====================================================
    // GET TASK RUNS OF OWN WORKFLOW RUN
    // =====================================================

    public List<TaskRun> getOwnedTaskRuns(Long workflowRunId) {

        // This checks WorkflowRun -> Workflow -> User ownership
        WorkflowRun workflowRun = getOwnedWorkflowRun(workflowRunId);

        return taskRunRepo.findByWorkflowRunId(workflowRun.getId());
    }


    // =====================================================
    // MAIN ENTRY POINT
    // =====================================================

    @Transactional
    public WorkflowRun executeWorkflow(Long workflowId) {

        // Make sure logged-in user owns this workflow
        Workflow workflow = getOwnedWorkflow(workflowId);

        // Validate and get execution order
        List<Long> executionOrder =
                graphService
                        .getExecutionOrder(workflowId)
                        .getOrderedTaskIds();

        // Create WorkflowRun
        WorkflowRun workflowRun = new WorkflowRun();

        workflowRun.setWorkflow(workflow);
        workflowRun.setStatus(
                WorkflowRun.WorkflowRunStatus.RUNNING
        );
        workflowRun.setStartedAt(LocalDateTime.now());

        workflowRun.setExecutionOrder(
                executionOrder.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","))
        );

        workflowRunRepo.save(workflowRun);


        // =================================================
        // CREATE TASK RUNS
        // =================================================

        for (Long taskId : executionOrder) {

            /*
             * Important:
             * Make sure the task actually belongs
             * to this workflow.
             */
            Task task = taskRepo
                    .findByIdAndWorkflowId(workflowId, taskId)
                    .orElseThrow(() ->
                            new RuntimeException("Task not found")
                    );

            TaskRun taskRun = new TaskRun();

            taskRun.setTask(task);
            taskRun.setWorkflowRun(workflowRun);
            taskRun.setStatus(
                    TaskRun.TaskRunStatus.PENDING
            );

            taskRunRepo.save(taskRun);
        }


        // =================================================
        // EXECUTE TASKS
        // =================================================

        runExecutionLoop(workflowRun);

        return workflowRunRepo.save(workflowRun);
    }


    // =====================================================
    // CORE EXECUTION LOOP
    // =====================================================

    private void runExecutionLoop(WorkflowRun workflowRun) {

        List<Long> executionOrder =
                Arrays.stream(
                                workflowRun
                                        .getExecutionOrder()
                                        .split(",")
                        )
                        .map(Long::valueOf)
                        .toList();

        try {

            for (Long taskId : executionOrder) {

                TaskRun taskRun = taskRunRepo
                        .findByWorkflowRunIdAndTaskId(
                                workflowRun.getId(),
                                taskId
                        )
                        .orElseThrow(() ->
                                new RuntimeException("TaskRun not found")
                        );


                // Skip already completed tasks
                if (taskRun.getStatus()
                        == TaskRun.TaskRunStatus.COMPLETED) {

                    continue;
                }


                boolean shouldContinue =
                        executeSingleTask(taskRun);


                // Manual task pauses workflow
                if (!shouldContinue) {

                    workflowRun.setStatus(
                            WorkflowRun.WorkflowRunStatus.WAITING
                    );

                    return;
                }
            }


            // Everything completed
            workflowRun.setStatus(
                    WorkflowRun.WorkflowRunStatus.COMPLETED
            );

            workflowRun.setEndedAt(
                    LocalDateTime.now()
            );


        } catch (Exception e) {

            workflowRun.setStatus(
                    WorkflowRun.WorkflowRunStatus.FAILED
            );

            workflowRun.setEndedAt(
                    LocalDateTime.now()
            );

            throw e;
        }
    }


    // =====================================================
    // EXECUTE SINGLE TASK
    // =====================================================

    private boolean executeSingleTask(TaskRun taskRun) {

        Task task = taskRun.getTask();


        // =================================================
        // MANUAL TASK
        // =================================================

        if (task.getTaskType() == Task.TaskType.MANUAL) {

            taskRun.setStatus(
                    TaskRun.TaskRunStatus.WAITING_FOR_USER
            );

            taskRun.setStartedAt(
                    LocalDateTime.now()
            );

            taskRunRepo.save(taskRun);

            // Pause workflow
            return false;
        }


        // =================================================
        // AUTOMATED TASK
        // =================================================

        try {

            taskRun.setStatus(
                    TaskRun.TaskRunStatus.RUNNING
            );

            taskRun.setStartedAt(
                    LocalDateTime.now()
            );

            taskRunRepo.save(taskRun);


            // Simulate automated task
            simulateExecution(task);


            taskRun.setStatus(
                    TaskRun.TaskRunStatus.COMPLETED
            );

            taskRun.setEndedAt(
                    LocalDateTime.now()
            );

            taskRunRepo.save(taskRun);

            return true;


        } catch (Exception e) {

            taskRun.setStatus(
                    TaskRun.TaskRunStatus.FAILED
            );

            taskRun.setEndedAt(
                    LocalDateTime.now()
            );

            taskRun.setErrorMessage(
                    e.getMessage()
            );

            taskRunRepo.save(taskRun);

            throw e;
        }
    }


    // =====================================================
    // SIMULATE AUTOMATED TASK
    // =====================================================

    private void simulateExecution(Task task) {

        try {

            if (task.getEstimatedDuration() != null) {

                Thread.sleep(
                        task.getEstimatedDuration() * 100L
                );
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                    "Execution interrupted"
            );
        }
    }


    // =====================================================
    // USER COMPLETES MANUAL TASK
    // =====================================================

    @Transactional
    public TaskRun completeManualTask(Long taskRunId) {

        TaskRun taskRun = taskRunRepo
                .findById(taskRunId)
                .orElseThrow(() ->
                        new RuntimeException("TaskRun not found")
                );


        // =================================================
        // CHECK OWNERSHIP
        // =================================================

        Long workflowId = taskRun
                .getWorkflowRun()
                .getWorkflow()
                .getId();

        getOwnedWorkflow(workflowId);


        // =================================================
        // CHECK TASK STATUS
        // =================================================

        if (taskRun.getStatus()
                != TaskRun.TaskRunStatus.WAITING_FOR_USER) {

            throw new RuntimeException(
                    "Task is not waiting for user"
            );
        }


        // =================================================
        // COMPLETE TASK
        // =================================================

        taskRun.setStatus(
                TaskRun.TaskRunStatus.COMPLETED
        );

        taskRun.setEndedAt(
                LocalDateTime.now()
        );

        taskRunRepo.save(taskRun);


        // =================================================
        // RESUME WORKFLOW
        // =================================================

        WorkflowRun workflowRun =
                taskRun.getWorkflowRun();

        workflowRun.setStatus(
                WorkflowRun.WorkflowRunStatus.RUNNING
        );

        workflowRunRepo.save(workflowRun);


        // Continue execution
        runExecutionLoop(workflowRun);

        return taskRun;
    }


    // =====================================================
    // GET WAITING MANUAL TASKS
    // =====================================================

    public List<TaskRun> getWaitingManualTasks(
            Long workflowRunId) {

        // First verify WorkflowRun ownership
        getOwnedWorkflowRun(workflowRunId);

        return taskRunRepo
                .findByWorkflowRunIdAndStatus(
                        workflowRunId,
                        TaskRun.TaskRunStatus.WAITING_FOR_USER
                );
    }
}
