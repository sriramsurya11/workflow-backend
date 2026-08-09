package com.example.myproject.Service;

import com.example.myproject.Model.User;
import com.example.myproject.Model.Workflow;
import com.example.myproject.Repostiory.*;
import com.example.myproject.dto.WorkflowUpdateDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
public class WorkflowService {

    private final WorkflowRepository workflowRepo;
    private final WorkflowRunRepository workflowRunRepo;
    private final TaskRunRepository taskRunRepo;
    private final TaskRepository taskRepo;
    private final TaskDependencyRepository dependencyRepo;
    private final UserRepository userRepository;

    public WorkflowService(WorkflowRepository workflowRepo,
                           WorkflowRunRepository workflowRunRepo,
                           TaskRunRepository taskRunRepo,
                           TaskRepository taskRepo,
                           TaskDependencyRepository dependencyRepo,
                           UserRepository userRepository) {
        this.workflowRepo = workflowRepo;
        this.workflowRunRepo = workflowRunRepo;
        this.taskRunRepo = taskRunRepo;
        this.taskRepo = taskRepo;
        this.dependencyRepo = dependencyRepo;
        this.userRepository = userRepository;
    }

    // public Workflow createWorkflow(Workflow workflow) {
    //     workflow.setCreatedAt(LocalDate.now());
    //     workflow.setStatus(Workflow.Status.DRAFT);
    //     return workflowRepo.save(workflow);
    // }
    public Workflow createWorkflow(Workflow workflow) {

    Authentication authentication =SecurityContextHolder.getContext().getAuthentication();

    String username = authentication.getName();

    User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

    workflow.setOwner(user);
    workflow.setCreatedAt(LocalDate.now());
    workflow.setStatus(Workflow.Status.DRAFT);

    return workflowRepo.save(workflow);
}

    // public List<Workflow> getAllWorkflows() {
    //     return workflowRepo.findAll();
    // }
    public List<Workflow> getAllWorkflows() {

    Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

    String username = authentication.getName();

    return workflowRepo.findByOwnerUsername(username);
}

    public Workflow getByIdWorkflows(Long id) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        return workflowRepo.findByIdAndOwnerUsername(id, username)
            .orElseThrow(() -> new RuntimeException("Workflow not found"));
        
    }

    @Transactional
    public void deleteWorkflows(Long id) {
        // workflowRepo.findById(id)
        //         .orElseThrow(() -> new RuntimeException("Workflow not found"));
        Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        workflowRepo.findByIdAndOwnerUsername(id, username)
            .orElseThrow(() -> new RuntimeException("Workflow not found"));
        taskRunRepo.deleteByWorkflowId(id);
        workflowRunRepo.deleteByWorkflowIdNative(id);
        dependencyRepo.deleteByWorkflowIdNative(id);
        taskRepo.deleteByWorkflowIdNative(id);
        workflowRepo.deleteById(id);
    }

    public Workflow updateWorkflows(Long id, WorkflowUpdateDTO dto) {
        // Workflow workflow = workflowRepo.findById(Id).orElseThrow();
        Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Workflow workflow = workflowRepo
        .findByIdAndOwnerUsername(id, username)
        .orElseThrow(() -> new RuntimeException("Workflow not found"));
        if (dto.getName() != null) workflow.setName(dto.getName());
        if (dto.getDescription() != null) workflow.setDescription(dto.getDescription());
        if (dto.getStatus() != null) workflow.setStatus(dto.getStatus());
        return workflowRepo.save(workflow);
    }
}