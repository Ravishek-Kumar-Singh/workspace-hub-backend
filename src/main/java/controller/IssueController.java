package com.example.demo.controller;

import com.example.demo.entity.Issue;
import com.example.demo.repository.IssueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/issues")
public class IssueController {

    @Autowired
    private IssueRepository issueRepository;

    @GetMapping
    public List<Issue> getAllIssues() {
        return issueRepository.findAll();
    }

    @PostMapping
    public Issue createIssue(@RequestBody Issue issue, Principal principal) {
        if (principal != null) {
            issue.setCreatedBy(principal.getName());
        } else {
            issue.setCreatedBy("Unknown");
        }

        if (issue.getStatus() == null || issue.getStatus().isEmpty()) {
            issue.setStatus("To Do");
        }

        if (issue.getPriority() == null || issue.getPriority().isEmpty()) {
            issue.setPriority("Medium");
        }

        Issue savedIssue = issueRepository.save(issue);
        savedIssue.setTicketKey("TCK-00" + savedIssue.getId());
        return issueRepository.save(savedIssue);
    }

    @PutMapping("/{id}")
    public Issue updateIssue(@PathVariable Long id, @RequestBody Issue updatedIssue) {
        return issueRepository.findById(id).map(existingIssue -> {
            existingIssue.setTitle(updatedIssue.getTitle());
            existingIssue.setDescription(updatedIssue.getDescription());
            existingIssue.setStatus(updatedIssue.getStatus());
            existingIssue.setAssignee(updatedIssue.getAssignee());
            existingIssue.setPriority(updatedIssue.getPriority());
            existingIssue.setDueDate(updatedIssue.getDueDate());
            existingIssue.setAttachment(updatedIssue.getAttachment());

            return issueRepository.save(existingIssue);
        }).orElseThrow(() -> new RuntimeException("Issue not found with id " + id));
    }
}