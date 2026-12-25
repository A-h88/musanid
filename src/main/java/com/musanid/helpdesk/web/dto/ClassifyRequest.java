package com.musanid.helpdesk.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Text to preview the AI classification before a ticket is submitted. */
public record ClassifyRequest(
        @NotBlank(message = "Text is required")
        @Size(max = 2000, message = "Text must be at most 2000 characters")
        String text) {
}
