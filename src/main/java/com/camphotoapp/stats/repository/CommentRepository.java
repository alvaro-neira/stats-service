package com.camphotoapp.stats.repository;

import com.camphotoapp.common.model.Comment;
import com.google.cloud.spring.data.firestore.FirestoreTemplate;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;

@Repository
public class CommentRepository {

    private final FirestoreTemplate firestoreTemplate;

    public CommentRepository(FirestoreTemplate firestoreTemplate) {
        this.firestoreTemplate = firestoreTemplate;
    }

    public void save(Comment comment) {
        firestoreTemplate.save(comment).block();
    }

    public List<Comment> findAll() {
        return firestoreTemplate.findAll(Comment.class).collectList().block();
    }

    public List<Comment> findAllSortedInversely() {
        List<Comment> comments = findAll();
        comments.sort(Comparator.comparing(Comment::getTimestamp).reversed());
        return comments;
    }
}
