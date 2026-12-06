package com.wrid.model;

import java.time.LocalDateTime;
import java.util.UUID;

/** A named, restorable snapshot of one chapter. */
public class RevisionSnapshot {
    private String id = UUID.randomUUID().toString();
    private String name;
    private String chapterId;
    private String chapterTitle;
    private String plainText;
    private String htmlContent;
    private LocalDateTime createdAt = LocalDateTime.now();
    public String getId() { return id; }
    public void setId(String value) { id = value; }
    public String getName() { return name == null ? "Revision" : name; }
    public void setName(String value) { name = value; }
    public String getChapterId() { return chapterId; }
    public void setChapterId(String value) { chapterId = value; }
    public String getChapterTitle() { return chapterTitle; }
    public void setChapterTitle(String value) { chapterTitle = value; }
    public String getPlainText() { return plainText == null ? "" : plainText; }
    public void setPlainText(String value) { plainText = value; }
    public String getHtmlContent() { return htmlContent; }
    public void setHtmlContent(String value) { htmlContent = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime value) { createdAt = value; }
    @Override public String toString() { return getName() + " — " + (createdAt == null ? "" : createdAt.toString().replace('T',' ')); }
}
