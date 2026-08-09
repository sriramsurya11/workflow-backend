package com.example.myproject.Controller;

import com.example.myproject.Model.Workflow;
import com.example.myproject.Service.WorkflowService;
import com.example.myproject.Service.WorkflowGraphService;

import com.example.myproject.dto.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@CrossOrigin(origins = {"http://localhost:3002", "https://workflow-frontend-self.vercel.app","https://sriflow-dev.vercel.app"})
@RestController
@RequestMapping("/api/workflows")
public class WorkflowController
{
    private final WorkflowService workflowService;
    private final WorkflowGraphService workflowGraphService;
    public WorkflowController(WorkflowService workflowService,WorkflowGraphService workflowGraphService) {
        this.workflowService = workflowService;
        this.workflowGraphService=workflowGraphService;
       
    }
    @PostMapping
    public Workflow createWorkflow(@RequestBody Workflow workflow) {
        return workflowService.createWorkflow(workflow);
    }
    @GetMapping
    public List<Workflow> getAllWorkflows() {
        return workflowService.getAllWorkflows();
    }
    @GetMapping("/{workflowId}")
    public Workflow getByIdWorkflows(@PathVariable Long workflowId) {
        return workflowService.getByIdWorkflows(workflowId);
    }
    @DeleteMapping("/{workflowId}")
    public void deleteWorkflows(@PathVariable Long workflowId) {
        workflowService.deleteWorkflows(workflowId);
    }
    @PutMapping("/{workflowId}")
    public Workflow updateWorkflowsPut(@PathVariable Long workflowId, @RequestBody WorkflowUpdateDTO dto){
        return workflowService.updateWorkflows(workflowId, dto);
    }
    @PatchMapping("/{workflowId}")
    public Workflow updateWorkflowsPatch(@PathVariable Long workflowId, @RequestBody WorkflowUpdateDTO dto){
        return workflowService.updateWorkflows(workflowId, dto);
    }
    @GetMapping("/{workflowId}/execution-order")
    public ExecutionOrderDTO getExecutionOrder(@PathVariable Long workflowId) {
        return workflowGraphService.getExecutionOrder(workflowId);
    }
    @GetMapping("/{workflowId}/validate")
    public WorkflowValidationDTO validateWorkflow(@PathVariable Long workflowId) {
        return workflowGraphService.validateWorkflow(workflowId);
    }
}
