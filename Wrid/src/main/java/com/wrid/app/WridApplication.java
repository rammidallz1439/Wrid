package com.wrid.app;

import com.wrid.model.BookProject;
import com.wrid.model.Chapter;
import com.wrid.storage.ProjectStore;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.web.HTMLEditor;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public class WridApplication extends Application {
    private Stage stage;
    private BookProject project;
    private Path projectFile;
    private HTMLEditor editor;
    private PauseTransition autosavePause;
    private TextField chapterTitle;
    private Label status;
    private Label wordCount;
    private Label topBookTitle;
    private Button themeButton;
    private ListView<Chapter> chapterList;
    private boolean dark = true;
    private boolean loadingEditor;
    private String currentPage = "";

    @Override public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Wrid — Writing Studio");
        stage.setMinWidth(1000);
        stage.setMinHeight(680);
        showWelcome();
        stage.show();
    }

    private void showWelcome() {
        Label logo = new Label("wrid."); logo.getStyleClass().add("brand");
        Label tagline = new Label("Your words. Your world."); tagline.getStyleClass().add("muted");
        Button create = primaryButton("Create a new book"); create.setOnAction(e -> createProject());
        Button open = new Button("Open existing project"); open.setOnAction(e -> openProject());
        VBox actions = new VBox(14, logo, tagline, new Region(), create, open);
        actions.setAlignment(Pos.CENTER); actions.setPadding(new Insets(48)); actions.setMaxWidth(430);
        VBox root = new VBox(actions); root.setAlignment(Pos.CENTER); root.getStyleClass().add("welcome");
        Scene scene = new Scene(root, 1200, 800);
        applyTheme(scene);
        stage.setScene(scene);
    }

    private void createProject() {
        TextInputDialog dialog = new TextInputDialog("Untitled Novel");
        dialog.setTitle("New book"); dialog.setHeaderText("Create a writing project");
        dialog.setContentText("Book title:");
        dialog.showAndWait().ifPresent(title -> {
            if (title.isBlank()) return;
            project = new BookProject(); project.setTitle(title.trim());
            FileChooser chooser = projectChooser(); chooser.setInitialFileName(safeName(title) + ".wrid");
            var selected = chooser.showSaveDialog(stage);
            if (selected == null) { project = null; return; }
            projectFile = selected.toPath();
            try { ProjectStore.save(project, projectFile); showEditor(); }
            catch (IOException ex) { error("Could not create project", ex); }
        });
    }

    private void openProject() {
        FileChooser chooser = projectChooser();
        var selected = chooser.showOpenDialog(stage);
        if (selected == null) return;
        try { projectFile = selected.toPath(); project = ProjectStore.load(projectFile); showEditor(); }
        catch (Exception ex) { error("Could not open project", ex); }
    }

    private FileChooser projectChooser() {
        FileChooser chooser = new FileChooser(); chooser.setTitle("Wrid project");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Wrid project (*.wrid)", "*.wrid"));
        return chooser;
    }

    private void showEditor() {
        BorderPane root = new BorderPane(); root.getStyleClass().add("app-root");
        root.setTop(buildTopBar()); root.setLeft(buildSidebar()); root.setCenter(buildWritingArea()); root.setBottom(buildStatusBar());
        Scene scene = new Scene(root, 1280, 820); applyTheme(scene);
        stage.setScene(scene); stage.setTitle(project.getTitle() + " — Wrid");
        refreshChapterList(); selectChapter(project.getChapters().get(0)); updateCounts();
    }

    private HBox buildTopBar() {
        Label logo = new Label("wrid."); logo.getStyleClass().add("brand-small");
        Label book = new Label(project.getTitle()); book.getStyleClass().add("top-book-title");
        Button save = new Button("Save"); save.setOnAction(e -> saveProject());
        themeButton = new Button(dark ? "Light mode" : "Dark mode");
        themeButton.setOnAction(e -> {
            dark = !dark;
            applyTheme(stage.getScene());
            themeButton.setText(dark ? "Light mode" : "Dark mode");
        });
        topBookTitle = book;
        Button export = new Button("Export text"); export.setOnAction(e -> exportText());
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(16, logo, new Separator(), book, spacer, export, themeButton, save);
        bar.setAlignment(Pos.CENTER_LEFT); bar.setPadding(new Insets(12, 20, 12, 20)); bar.getStyleClass().add("topbar");
        return bar;
    }

    private VBox buildSidebar() {
        Label heading = new Label("YOUR BOOK"); heading.getStyleClass().add("section-label");
        Button metadata = sidebarButton("Book details"); metadata.setOnAction(e -> showMetadata());
        Label structure = new Label("MANUSCRIPT"); structure.getStyleClass().add("section-label");
        Button add = sidebarButton("+  Add chapter"); add.setOnAction(e -> addChapter());
        chapterList = new ListView<>(); chapterList.getStyleClass().add("chapter-list");
        chapterList.setCellFactory(list -> new ListCell<>() {
            @Override protected void updateItem(Chapter item, boolean empty) {
                super.updateItem(item, empty); setText(empty || item == null ? null : item.getTitle());
            }
        });
        chapterList.getSelectionModel().selectedItemProperty().addListener((obs, old, value) -> {
            if (value != null && !loadingEditor) selectChapter(value);
        });
        Label pages = new Label("BOOK PAGES"); pages.getStyleClass().add("section-label");
        Button titlePage = sidebarButton("Title page"); titlePage.setOnAction(e -> showGeneratedPage("Title page"));
        Button copyright = sidebarButton("Copyright page"); copyright.setOnAction(e -> showGeneratedPage("Copyright page"));
        Button contents = sidebarButton("Contents"); contents.setOnAction(e -> showGeneratedPage("Contents"));
        Button back = sidebarButton("Back to welcome"); back.setOnAction(e -> showWelcome());
        VBox side = new VBox(10, heading, metadata, structure, add, chapterList, pages, titlePage, copyright, contents, new Separator(), back);
        side.setPadding(new Insets(20, 14, 18, 14)); side.setPrefWidth(245); side.getStyleClass().add("sidebar");
        VBox.setVgrow(chapterList, Priority.ALWAYS);
        return side;
    }

    private VBox buildWritingArea() {
        Label mode = new Label("MANUSCRIPT EDITOR"); mode.getStyleClass().add("section-label");
        chapterTitle = new TextField(); chapterTitle.getStyleClass().add("chapter-heading");
        chapterTitle.setPromptText("Chapter title");
        chapterTitle.textProperty().addListener((obs, old, value) -> {
            if (!loadingEditor && currentChapter() != null) { currentChapter().setTitle(value); refreshChapterListSelection(); scheduleSave(); }
        });
        editor = new HTMLEditor();
        editor.setPrefHeight(600);
        editor.getStyleClass().add("manuscript-editor");
        autosavePause = new PauseTransition(Duration.millis(900));
        autosavePause.setOnFinished(e -> saveProject());
        editor.setOnKeyPressed(e -> {
            if (e.isControlDown() && e.getCode() == KeyCode.S) {
                saveProject();
                e.consume();
            }
        });
        editor.setOnKeyReleased(e -> {
            if (!loadingEditor && currentChapter() != null && currentPage.isBlank()) {
                syncCurrentChapterFromEditor();
                updateCounts();
                scheduleSave();
            }
        });
        editor.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (wasFocused && !isFocused && !loadingEditor && currentChapter() != null && currentPage.isBlank()) {
                syncCurrentChapterFromEditor();
                updateCounts();
                scheduleSave();
            }
        });
        editor.setOnMouseReleased(e -> {
            if (!loadingEditor && currentChapter() != null && currentPage.isBlank()) {
                syncCurrentChapterFromEditor();
                updateCounts();
                scheduleSave();
            }
        });
        Label hint = new Label("Format text with the editor toolbar. Your manuscript is saved locally on this device."); hint.getStyleClass().add("muted");
        VBox area = new VBox(14, mode, chapterTitle, editor, hint);
        area.setPadding(new Insets(34, 7, 22, 42)); area.getStyleClass().add("writing-area");
        VBox.setVgrow(editor, Priority.ALWAYS);
        return area;
    }

    private HBox buildStatusBar() {
        status = new Label("Ready"); wordCount = new Label("0 words");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(status, spacer, wordCount); bar.setPadding(new Insets(8, 18, 8, 18)); bar.getStyleClass().add("statusbar");
        return bar;
    }

    private void selectChapter(Chapter chapter) {
        if (chapter == null || editor == null) return;
        loadingEditor = true; currentPage = "";
        chapterTitle.setText(chapter.getTitle());
        String html = chapter.getHtmlContent();
        if (html == null || html.isBlank()) html = htmlFromPlainText(chapter.getText() == null ? "" : chapter.getText());
        editor.setHtmlText(html);
        editor.setDisable(false); chapterTitle.setEditable(true);
        updateCounts(); loadingEditor = false;
    }

    private Chapter currentChapter() {
        if (project == null || chapterList == null) return null;
        return chapterList.getSelectionModel().getSelectedItem();
    }

    private void addChapter() {
        flushCurrentEditor();
        Chapter chapter = new Chapter("Chapter " + (project.getChapters().size() + 1), "");
        project.getChapters().add(chapter); refreshChapterList(); chapterList.getSelectionModel().select(chapter);
        selectChapter(chapter); saveProject();
    }

    private void refreshChapterList() {
        if (chapterList == null) return;
        chapterList.getItems().setAll(project.getChapters());
    }

    private void refreshChapterListSelection() {
        if (chapterList != null) chapterList.refresh();
    }

    private void showGeneratedPage(String page) {
        flushCurrentEditor(); currentPage = page;
        loadingEditor = true; chapterTitle.setText(page); chapterTitle.setEditable(false);
        editor.setHtmlText(htmlFromPlainText(generatedPage(page))); editor.setDisable(true); loadingEditor = false;
        updateCounts();
    }

    private String generatedPage(String page) {
        return switch (page) {
            case "Title page" -> project.getTitle() + "\n\n" + (project.getAuthor().isBlank() ? "Author name" : project.getAuthor());
            case "Copyright page" -> project.getCopyright().isBlank()
                    ? "Copyright © " + java.time.Year.now().getValue() + " " + project.getAuthor() + "\n\nAll rights reserved. No part of this publication may be reproduced without permission of the copyright holder.\n\nFirst edition."
                    : project.getCopyright();
            case "Contents" -> {
                StringBuilder contents = new StringBuilder("Contents\n\n");
                for (int i = 0; i < project.getChapters().size(); i++) contents.append(i + 1).append(". ").append(project.getChapters().get(i).getTitle()).append("\n");
                yield contents.toString();
            }
            default -> "";
        };
    }

    private void showMetadata() {
        Dialog<ButtonType> dialog = new Dialog<>(); dialog.setTitle("Book details"); dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField title = new TextField(project.getTitle()); TextField author = new TextField(project.getAuthor());
        TextArea copyright = new TextArea(project.getCopyright()); copyright.setPrefRowCount(4);
        GridPane grid = new GridPane(); grid.setHgap(12); grid.setVgap(12); grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("Book title"), title); grid.addRow(1, new Label("Author"), author); grid.addRow(2, new Label("Copyright text"), copyright);
        dialog.getDialogPane().setContent(grid);
        dialog.showAndWait().filter(result -> result == ButtonType.OK).ifPresent(result -> {
            project.setTitle(title.getText().trim()); project.setAuthor(author.getText().trim()); project.setCopyright(copyright.getText());
            stage.setTitle(project.getTitle() + " — Wrid");
            if (topBookTitle != null) topBookTitle.setText(project.getTitle());
            saveProject();
        });
    }

    private void flushCurrentEditor() {
        if (editor != null && currentChapter() != null && currentPage.isBlank()) {
            syncCurrentChapterFromEditor(); currentChapter().setTitle(chapterTitle.getText());
        }
    }

    private void scheduleSave() {
        if (status != null) status.setText("Unsaved changes…");
        if (autosavePause != null) autosavePause.playFromStart();
    }

    private void saveProject() {
        if (project == null || projectFile == null) return;
        flushCurrentEditor();
        try { ProjectStore.save(project, projectFile); if (status != null) status.setText("Saved locally"); }
        catch (IOException ex) { error("Could not save project", ex); }
    }

    private void exportText() {
        flushCurrentEditor(); FileChooser chooser = new FileChooser(); chooser.setTitle("Export manuscript");
        chooser.setInitialFileName(safeName(project.getTitle()) + ".txt");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text file", "*.txt"));
        var file = chooser.showSaveDialog(stage); if (file == null) return;
        StringBuilder output = new StringBuilder(project.getTitle()).append("\n");
        if (!project.getAuthor().isBlank()) output.append(project.getAuthor()).append("\n");
        output.append("\n").append(generatedPage("Copyright page")).append("\n\n").append(generatedPage("Contents")).append("\n\n");
        for (Chapter chapter : project.getChapters()) output.append("\n\n").append(chapter.getTitle()).append("\n\n").append(chapter.getText()).append("\n");
        try { java.nio.file.Files.writeString(file.toPath(), output.toString()); status.setText("Exported text manuscript"); }
        catch (IOException ex) { error("Export failed", ex); }
    }

    private void syncCurrentChapterFromEditor() {
        if (currentChapter() == null || editor == null) return;
        String html = editor.getHtmlText();
        currentChapter().setHtmlContent(html);
        currentChapter().setText(plainTextFromHtml(html));
    }

    private String htmlFromPlainText(String text) {
        String escaped = text == null ? "" : text.replace("&", "&amp;")
                .replace("<", "&lt;").replace(">", "&gt;");
        return "<html><body contenteditable='true'><p>" +
                escaped.replace("\r\n", "\n").replace("\n", "</p><p>") +
                "</p></body></html>";
    }

    private String plainTextFromHtml(String html) {
        if (html == null || html.isBlank()) return "";
        String text = html.replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("(?i)</(p|div|li|h[1-6])>", "\n")
                .replaceAll("<[^>]*>", "");
        return text.replace("&nbsp;", " ").replace("&amp;", "&")
                .replace("&lt;", "<").replace("&gt;", ">")
                .replace("&quot;", "\"").replace("&#39;", "'");
    }

    private void updateCounts() {
        if (wordCount == null || editor == null) return;
        String text = plainTextFromHtml(editor.getHtmlText()).trim(); int words = text.isEmpty() ? 0 : text.split("\\s+").length;
        wordCount.setText(words + (words == 1 ? " word" : " words"));
    }

    private void applyTheme(Scene scene) {
        String css = dark ? "/com/wrid/styles/dark.css" : "/com/wrid/styles/light.css";
        // Replace the active theme stylesheet in-place. Do not rebuild the Scene
        // or call Stage.setScene() for a theme change: doing so can disrupt window
        // focus/state on some Windows + JavaFX combinations.
        scene.getStylesheets().setAll(
                Objects.requireNonNull(getClass().getResource(css)).toExternalForm()
        );
    }

    private Button primaryButton(String text) { Button b = new Button(text); b.getStyleClass().add("primary-button"); return b; }
    private Button sidebarButton(String text) { Button b = new Button(text); b.getStyleClass().add("sidebar-button"); b.setMaxWidth(Double.MAX_VALUE); b.setAlignment(Pos.CENTER_LEFT); return b; }
    private String safeName(String value) { return value.replaceAll("[^a-zA-Z0-9._-]+", "_"); }
    private void error(String title, Exception ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK); alert.setTitle(title); alert.setHeaderText(title); alert.showAndWait();
    }

    @Override public void stop() { saveProject(); }
    public static void main(String[] args) { launch(args); }
}
