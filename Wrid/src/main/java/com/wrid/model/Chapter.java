package com.wrid.model;

import java.util.UUID;

public class Chapter {
    private String id = UUID.randomUUID().toString();
    private String title;
    private String text;
    // Rich HTML content preserves bold, italic, underline and paragraph formatting.
    private String htmlContent;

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
    @Override public String toString() { return title; }
}
