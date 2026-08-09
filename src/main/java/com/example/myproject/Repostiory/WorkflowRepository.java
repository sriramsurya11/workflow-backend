package com.example.myproject.Repostiory;

import com.example.myproject.Model.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
import java.util.Optional;

public interface WorkflowRepository extends JpaRepository<Workflow, Long> {
    List<Workflow> findByOwnerUsername(String username);
    Optional<Workflow> findByIdAndOwnerUsername(Long id, String username);
}