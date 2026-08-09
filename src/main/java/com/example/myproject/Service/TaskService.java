package com.example.myproject.Service;

import com.example.myproject.Model.Task;
import com.example.myproject.Model.Workflow;
import com.example.myproject.Repostiory.*;
import com.example.myproject.dto.TaskResponseDTO;
import com.example.myproject.dto.TaskUpdateDTO;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepo;
    private final WorkflowRepository workflowRepo;
    private final TaskDependencyRepository dependencyRepo;
    private final TaskRunRepository taskRunRepo;

    public TaskService(TaskRepository taskRepo,
                       WorkflowRepository workflowRepo,
                       TaskDependencyRepository dependencyRepo,
                       TaskRunRepository taskRunRepo) {

        this.taskRepo = taskRepo;
        this.workflowRepo = workflowRepo;
        this.dependencyRepo = dependencyRepo;
        this.taskRunRepo = taskRunRepo;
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
    // CREATE TASK
    // =====================================================

    public Task createTask(Long workflowId, Task task) {

        // Make sure logged-in user owns this workflow
        Workflow workflow = getOwnedWorkflow(workflowId);

        task.setWorkflow(workflow);
        task.setCreatedAt(LocalDate.now());

        return taskRepo.save(task);
    }


    // =====================================================
    // GET ALL TASKS OF A WORKFLOW
    // =====================================================

    public List<TaskResponseDTO> getTasksByWorkflow(Long workflowId) {

        // First verify ownership
        getOwnedWorkflow(workflowId);

        return taskRepo.findByWorkflowId(workflowId)
                .stream()
                .map(task -> {

                    TaskResponseDTO dto = new TaskResponseDTO();

                    dto.setId(task.getId());
                    dto.setDescription(task.getDescription());

                    dto.setTaskType(
                            task.getTaskType() != null
                                    ? task.getTaskType().name()
                                    : null
                    );

                    dto.setName(task.getName());
                    dto.setEstimatedDuration(task.getEstimatedDuration());

                    dto.setIncomingDependencyIds(
                            task.getIncomingDependencies()
                                    .stream()
                                    .map(dep -> dep.getSourceTask().getId())
                                    .toList()
                    );

                    dto.setOutgoingDependencyIds(
                            task.getOutgoingDependencies()
                                    .stream()
                                    .map(dep -> dep.getTargetTask().getId())
                                    .toList()
                    );

                    return dto;

                })
                .toList();
    }


    // =====================================================
    // GET SINGLE TASK
    // =====================================================

    public TaskResponseDTO getByTaskId(Long taskId, Long workflowId) {

        // First verify workflow ownership
        getOwnedWorkflow(workflowId);

        Task task = taskRepo
                .findByIdAndWorkflowId(taskId, workflowId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        TaskResponseDTO dto = new TaskResponseDTO();

        dto.setId(task.getId());

        dto.setTaskType(
                task.getTaskType() != null
                        ? task.getTaskType().name()
                        : null
        );

        dto.setName(task.getName());
        dto.setDescription(task.getDescription());
        dto.setEstimatedDuration(task.getEstimatedDuration());

        dto.setIncomingDependencyIds(
                task.getIncomingDependencies()
                        .stream()
                        .map(dep -> dep.getSourceTask().getId())
                        .toList()
        );

        dto.setOutgoingDependencyIds(
                task.getOutgoingDependencies()
                        .stream()
                        .map(dep -> dep.getTargetTask().getId())
                        .toList()
        );

        return dto;
    }


    // =====================================================
    // DELETE TASK
    // =====================================================

    @Transactional
    public void deleteTask(Long workflowId, Long taskId) {

        // First verify workflow ownership
        getOwnedWorkflow(workflowId);

        taskRepo
                .findByIdAndWorkflowId(taskId, workflowId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        taskRunRepo.deleteByTaskIdNative(taskId);

        dependencyRepo.deleteByTaskIdNative(taskId);

        taskRepo.deleteByIdNative(taskId);
    }


    // =====================================================
    // UPDATE TASK
    // =====================================================

    public TaskResponseDTO updateTasks(
            Long workflowId,
            Long taskId,
            TaskUpdateDTO dto) {

        // First verify workflow ownership
        getOwnedWorkflow(workflowId);

        Task task = taskRepo
                .findByIdAndWorkflowId( taskId,workflowId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (dto.getName() != null) {
            task.setName(dto.getName());
        }

        if (dto.getTaskType() != null) {
            task.setTaskType(dto.getTaskType());
        }

        if (dto.getDescription() != null) {
            task.setDescription(dto.getDescription());
        }

        if (dto.getEstimatedDuration() != null) {
            task.setEstimatedDuration(dto.getEstimatedDuration());
        }

        taskRepo.save(task);

        TaskResponseDTO responseDTO = new TaskResponseDTO();

        responseDTO.setId(task.getId());

        responseDTO.setTaskType(
                task.getTaskType() != null
                        ? task.getTaskType().name()
                        : null
        );

        responseDTO.setName(task.getName());
        responseDTO.setDescription(task.getDescription());
        responseDTO.setEstimatedDuration(task.getEstimatedDuration());

        responseDTO.setIncomingDependencyIds(
                task.getIncomingDependencies()
                        .stream()
                        .map(dep -> dep.getSourceTask().getId())
                        .toList()
        );

        responseDTO.setOutgoingDependencyIds(
                task.getOutgoingDependencies()
                        .stream()
                        .map(dep -> dep.getTargetTask().getId())
                        .toList()
        );

        return responseDTO;
    }
}