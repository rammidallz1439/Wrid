package com.wrid.model;

import java.util.UUID;

public class Chapter {
    private String id = UUID.randomUUID().toString();
    private String title;
    private String text;
    // Rich HTML content preserves bold, italic, underline and paragraph formatting.
    private String htmlContent;
    // Private planning notes are stored with the chapter but are not exported.
    private String notes = "";
    private String scenePlan = "";
    private String annotations = "";

    public Chapter() { this("New Chapter", ""); }
    public Chapter(String title, String text) { this.title = title; this.text = text; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getHtmlContent() { return htmlContent; }
    public void setHtmlContent(String htmlContent) { this.htmlContent = htmlContent; }
    public String getNotes() { return notes == null ? "" : notes; }
    public void setNotes(String notes) { this.notes = notes == null ? "" : notes; }
    public String getScenePlan() { return scenePlan == null ? "" : scenePlan; }
    public void setScenePlan(String value) { scenePlan = value == null ? "" : value; }
    public String getAnnotations() { return annotations == null ? "" : annotations; }
    public void setAnnotations(String value) { annotations = value == null ? "" : value; }
    @Override public String toString() { return title; }
}
