package com.hariom.noticeboard.web;

import com.hariom.noticeboard.model.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;


public class NoticeForm {
    private Long id;
    @NotBlank(message = "Title is required") @Size(max = 150, message = "Keep the title under 150 characters")
    private String title;
    @NotBlank(message = "Write the notice text") @Size(max = 5000, message = "Maximum 5000 characters")
    private String content;
    @NotNull private Classification classification = Classification.PUBLIC;
    @NotNull private Priority priority = Priority.NORMAL;
    @NotBlank @Size(max = 60) @Pattern(regexp = "^[\\p{L}\\p{N} ._-]+$", message = "Use letters, numbers, spaces, . _ - only")
    private String targetGroup = "ALL";
    private boolean pinned;
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") private LocalDateTime publishAt;
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") private LocalDateTime expiresAt;

    public static NoticeForm from(Notice n) {
        NoticeForm f = new NoticeForm();
        f.id = n.getId(); f.title = n.getTitle(); f.content = n.getContent();
        f.classification = n.getClassification(); f.priority = n.getPriority();
        f.targetGroup = n.getTargetGroup(); f.pinned = n.isPinned();
        f.publishAt = n.getPublishAt(); f.expiresAt = n.getExpiresAt();
        return f;
    }

    // ---------- Getters and setters ----------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Classification getClassification() {
        return classification;
    }

    public void setClassification(Classification classification) {
        this.classification = classification;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public String getTargetGroup() {
        return targetGroup;
    }

    public void setTargetGroup(String targetGroup) {
        this.targetGroup = targetGroup;
    }

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    public LocalDateTime getPublishAt() {
        return publishAt;
    }

    public void setPublishAt(LocalDateTime publishAt) {
        this.publishAt = publishAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}
