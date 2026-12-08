package com.camphotoapp.stats.controller;

import com.camphotoapp.common.model.Comment;
import com.camphotoapp.stats.repository.CommentRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CommentController {
    private final CommentRepository repository;

    public CommentController(CommentRepository repository) {
        this.repository = repository;
    }

    @GetMapping({"/comments", "/comments/"})
    public String showCommentsPage(Model model) {
        List<Comment> comments = repository.findAllSortedInversely();
        model.addAttribute("comments", comments);
        Map<String, List<String>> images = new HashMap<>();
        for (Comment comment : comments) {
            images.put(comment.getCommentId(), ImageAttachments.safeImages(comment.getAttachments()));
        }
        model.addAttribute("images", images);
        return "comments"; // Maps to comments.html
    }
}