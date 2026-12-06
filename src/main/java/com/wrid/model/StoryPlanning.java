package com.wrid.model;

/** Persistent planning workspace kept separately from manuscript chapter text. */
public class StoryPlanning {
    private String outline = "";
    private String characters = "";
    private String scenes = "";
    private String research = "";
    public String getOutline() { return outline == null ? "" : outline; }
    public void setOutline(String value) { outline = value == null ? "" : value; }
    public String getCharacters() { return characters == null ? "" : characters; }
    public void setCharacters(String value) { characters = value == null ? "" : value; }
    public String getScenes() { return scenes == null ? "" : scenes; }
    public void setScenes(String value) { scenes = value == null ? "" : value; }
    public String getResearch() { return research == null ? "" : research; }
    public void setResearch(String value) { research = value == null ? "" : value; }
}
