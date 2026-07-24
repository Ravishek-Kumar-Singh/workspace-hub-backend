package com.example.demo.controller;

import com.example.demo.entity.Comment;
import com.example.demo.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @Autowired
    private CommentRepository commentRepository;

    @GetMapping("/issue/{issueId}")
    public List<Comment> getCommentsForIssue(@PathVariable Long issueId) {
        return commentRepository.findByIssueIdOrderByCreatedAtAsc(issueId);
    }

    @PostMapping("/issue/{issueId}")
    public Comment addComment(@PathVariable Long issueId, @RequestBody Comment comment, Principal principal) {
        comment.setIssueId(issueId);

        if (principal != null) {
            comment.setAuthor(principal.getName());
        } else {
            comment.setAuthor("Unknown");
        }

        return commentRepository.save(comment);
    }
}