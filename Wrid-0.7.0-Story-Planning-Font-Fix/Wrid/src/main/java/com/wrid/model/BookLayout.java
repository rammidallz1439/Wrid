package com.wrid.model;

/** Persistent print and export layout preferences for a book. */
public class BookLayout {
    private String pageSize = "A5";
    private double marginTop = 20;
    private double marginBottom = 20;
    private double marginLeft = 20;
    private double marginRight = 20;
    private String bodyFont = "Georgia";
    private double fontSize = 11;
    private double lineSpacing = 1.35;
    private double paragraphSpacing = 6;
    private double firstLineIndent = 5;
    private boolean pageNumbers = true;
    private boolean runningHeader = false;

    public String getPageSize() { return pageSize; }
    public void setPageSize(String value) { pageSize = value == null ? "A5" : value; }
    public double getMarginTop() { return marginTop; }
    public void setMarginTop(double value) { marginTop = clamp(value, 5, 60); }
    public double getMarginBottom() { return marginBottom; }
    public void setMarginBottom(double value) { marginBottom = clamp(value, 5, 60); }
    public double getMarginLeft() { return marginLeft; }
    public void setMarginLeft(double value) { marginLeft = clamp(value, 5, 60); }
    public double getMarginRight() { return marginRight; }
    public void setMarginRight(double value) { marginRight = clamp(value, 5, 60); }
    public String getBodyFont() { return bodyFont; }
    public void setBodyFont(String value) { bodyFont = value == null || value.isBlank() ? "Georgia" : value; }
    public double getFontSize() { return fontSize; }
    public void setFontSize(double value) { fontSize = clamp(value, 8, 24); }
    public double getLineSpacing() { return lineSpacing; }
    public void setLineSpacing(double value) { lineSpacing = clamp(value, 1, 2.5); }
    public double getParagraphSpacing() { return paragraphSpacing; }
    public void setParagraphSpacing(double value) { paragraphSpacing = clamp(value, 0, 30); }
    public double getFirstLineIndent() { return firstLineIndent; }
    public void setFirstLineIndent(double value) { firstLineIndent = clamp(value, 0, 25); }
    public boolean isPageNumbers() { return pageNumbers; }
    public void setPageNumbers(boolean value) { pageNumbers = value; }
    public boolean isRunningHeader() { return runningHeader; }
    public void setRunningHeader(boolean value) { runningHeader = value; }

    private static double clamp(double value, double min, double max) {
        if (!Double.isFinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }
}
