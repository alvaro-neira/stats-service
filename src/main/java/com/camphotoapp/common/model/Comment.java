package com.camphotoapp.common.model;

import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.spring.data.firestore.Document;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Data
@NoArgsConstructor
@Document(collectionName = "comments")
public class Comment {
    @DocumentId
    private String commentId;
    private CommentType type;
    private String message;
    private Instant timestamp;
    private String personName;
    private String userEmail;
    private List<String> attachments;
    private CommentStatus status;
    private String createdByIp;
    private String userAgent;
    private Locale locale;
}
