package com.wrid.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BookProject {
    private String id = UUID.randomUUID().toString();
    private String title = "Untitled Book";
    private String author = "";
    private String copyright = "";
    private String language = "English";
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
    private List<Chapter> chapters = new ArrayList<>();
    private int dailyWordGoal = 500;
    private int dailyWordsWritten = 0;
    private int lastTrackedTotalWords = 0;
    private String dailyTrackingDate = "";
    private BookLayout layout = new BookLayout();
    private StoryPlanning storyPlanning = new StoryPlanning();
    private List<RevisionSnapshot> revisionSnapshots = new ArrayList<>();

    public BookProject() {
        chapters.add(new Chapter("Chapter 1", ""));
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getCopyright() { return copyright; }
    public void setCopyright(String copyright) { this.copyright = copyright; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public int getDailyWordGoal() { return dailyWordGoal; }
    public void setDailyWordGoal(int dailyWordGoal) { this.dailyWordGoal = Math.max(1, dailyWordGoal); }
    public int getDailyWordsWritten() { return dailyWordsWritten; }
    public void setDailyWordsWritten(int dailyWordsWritten) { this.dailyWordsWritten = Math.max(0, dailyWordsWritten); }
    public int getLastTrackedTotalWords() { return lastTrackedTotalWords; }
    public void setLastTrackedTotalWords(int lastTrackedTotalWords) { this.lastTrackedTotalWords = Math.max(0, lastTrackedTotalWords); }
    public String getDailyTrackingDate() { return dailyTrackingDate; }
    public void setDailyTrackingDate(String dailyTrackingDate) { this.dailyTrackingDate = dailyTrackingDate; }
    public BookLayout getLayout() { if (layout == null) layout = new BookLayout(); return layout; }
    public void setLayout(BookLayout layout) { this.layout = layout == null ? new BookLayout() : layout; }
    public StoryPlanning getStoryPlanning() { if (storyPlanning == null) storyPlanning = new StoryPlanning(); return storyPlanning; }
    public void setStoryPlanning(StoryPlanning value) { storyPlanning = value == null ? new StoryPlanning() : value; }
    public List<RevisionSnapshot> getRevisionSnapshots() { if (revisionSnapshots == null) revisionSnapshots = new ArrayList<>(); return revisionSnapshots; }
    public void setRevisionSnapshots(List<RevisionSnapshot> value) { revisionSnapshots = value == null ? new ArrayList<>() : value; }
    public List<Chapter> getChapters() { return chapters; }
    public void setChapters(List<Chapter> chapters) { this.chapters = chapters == null ? new ArrayList<>() : chapters; }
}
