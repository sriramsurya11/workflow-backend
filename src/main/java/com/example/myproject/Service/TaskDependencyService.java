package com.example.myproject.Service;

import com.example.myproject.Model.Task;
import com.example.myproject.Model.TaskDependency;
import com.example.myproject.Model.Workflow;
import com.example.myproject.Repostiory.TaskDependencyRepository;
import com.example.myproject.Repostiory.TaskRepository;
import com.example.myproject.Repostiory.WorkflowRepository;
import com.example.myproject.dto.TaskDependencyResponseDTO;

import org.springframework.stereotype.Service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;

@Service
public class TaskDependencyService {

    private final TaskDependencyRepository dependencyRepo;
    private final TaskRepository taskRepo;
    private final WorkflowRepository workflowRepo;

    public TaskDependencyService(
            TaskDependencyRepository dependencyRepo,
            TaskRepository taskRepo,
            WorkflowRepository workflowRepo) {

        this.dependencyRepo = dependencyRepo;
        this.taskRepo = taskRepo;
        this.workflowRepo = workflowRepo;
    }


    // =====================================================
    // CHECK WHETHER LOGGED-IN USER OWNS WORKFLOW
    // =====================================================

    private Workflow getOwnedWorkflow(Long workflowId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        return workflowRepo
                .findByIdAndOwnerUsername(workflowId, username)
                .orElseThrow(() ->
                        new RuntimeException("Workflow not found"));
    }


    // =====================================================
    // ADD DEPENDENCY
    // =====================================================

    public TaskDependencyResponseDTO addDependency(
            Long sourceTaskId,
            Long targetTaskId,
            Long workflowId) {

        // 1. Verify logged-in user owns workflow
        Workflow workflow = getOwnedWorkflow(workflowId);


        // 2. Get source task
        Task source = taskRepo
                .findByIdAndWorkflowId(sourceTaskId, workflowId)
                .orElseThrow(() ->
                        new RuntimeException("Source task not found"));


        // 3. Get target task
        Task target = taskRepo
                .findByIdAndWorkflowId(targetTaskId, workflowId)
                .orElseThrow(() ->
                        new RuntimeException("Target task not found"));


        // 4. Create dependency
        TaskDependency dependency = new TaskDependency();

        dependency.setWorkflow(workflow);
        dependency.setSourceTask(source);
        dependency.setTargetTask(target);

        TaskDependency saved =
                dependencyRepo.save(dependency);


        // 5. Create response
        TaskDependencyResponseDTO dto =
                new TaskDependencyResponseDTO();

        dto.setId(saved.getId());
        dto.setSourceTask(source.getId());
        dto.setTargetTask(target.getId());

        return dto;
    }


    // =====================================================
    // GET ALL DEPENDENCIES
    // =====================================================

    public List<TaskDependencyResponseDTO> getAllDependency(
            Long workflowId) {

        // Verify ownership first
        getOwnedWorkflow(workflowId);

        return dependencyRepo
                .findByWorkflowId(workflowId)
                .stream()
                .map(dep -> {

                    TaskDependencyResponseDTO dto =
                            new TaskDependencyResponseDTO();

                    dto.setId(dep.getId());
                    dto.setSourceTask(
                            dep.getSourceTask().getId()
                    );
                    dto.setTargetTask(
                            dep.getTargetTask().getId()
                    );

                    return dto;

                })
                .toList();
    }


    // =====================================================
    // DELETE DEPENDENCY
    // =====================================================

    public void deleteDependency(Long dependencyId) {

        TaskDependency dependency =
                dependencyRepo.findById(dependencyId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Dependency not found"
                                ));

        // Get workflow from dependency
        Long workflowId =
                dependency.getWorkflow().getId();

        // Verify current user owns workflow
        getOwnedWorkflow(workflowId);

        dependencyRepo.deleteById(dependencyId);
    }


    // =====================================================
    // GET DEPENDENCIES OF A TASK
    // =====================================================

    public List<TaskDependencyResponseDTO> getByTaskId(
            Long workflowId,
            Long taskId) {

        // Verify workflow ownership
        getOwnedWorkflow(workflowId);

        // Verify task belongs to workflow
        taskRepo.findByIdAndWorkflowId(taskId, workflowId)
                .orElseThrow(() ->
                        new RuntimeException("Task not found"));

        List<TaskDependencyResponseDTO> allDependency =
                new ArrayList<>();


        // Dependencies where task is TARGET
        allDependency.addAll(
                dependencyRepo
                        .findByWorkflowIdAndTargetTaskId(
                                workflowId,
                                taskId
                        )
                        .stream()
                        .map(dep -> {

                            TaskDependencyResponseDTO dto =
                                    new TaskDependencyResponseDTO();

                            dto.setId(dep.getId());

                            dto.setSourceTask(
                                    dep.getSourceTask().getId()
                            );

                            dto.setTargetTask(
                                    dep.getTargetTask().getId()
                            );

                            return dto;

                        })
                        .toList()
        );


        // Dependencies where task is SOURCE
        allDependency.addAll(
                dependencyRepo
                        .findByWorkflowIdAndSourceTaskId(
                                workflowId,
                                taskId
                        )
                        .stream()
                        .map(dep -> {

                            TaskDependencyResponseDTO dto =
                                    new TaskDependencyResponseDTO();

                            dto.setId(dep.getId());

                            dto.setSourceTask(
                                    dep.getSourceTask().getId()
                            );

                            dto.setTargetTask(
                                    dep.getTargetTask().getId()
                            );

                            return dto;

                        })
                        .toList()
        );


        return allDependency;
    }
}