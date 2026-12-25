package com.musanid.helpdesk.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CommentRequest {

    @NotBlank(message = "Comment cannot be empty")
    @Size(max = 1000, message = "Comment must be at most 1000 characters")
    private String body;

    public CommentRequest() {
    }

    public CommentRequest(String body) {
        this.body = body;
    }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
}
