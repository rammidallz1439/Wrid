package com.wrid.app;

import com.wrid.model.BookProject;
import com.wrid.model.Chapter;
import com.wrid.model.BookLayout;
import com.wrid.export.BookExporter;
import com.wrid.storage.ProjectStore;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.web.HTMLEditor;
import javafx.scene.web.WebView;
import javafx.concurrent.Worker;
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
    private Scene mainScene;
    private BookProject project;
    private Path projectFile;
    private HTMLEditor editor;
    private PauseTransition autosavePause;
    private TextField chapterTitle;
    private Label status;
    private Label wordCount;
    private Label topBookTitle;
    private Label statisticsLabel;
    private Label goalLabel;
    private ProgressBar goalProgress;
    private Button goalButton;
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
        stage.setWidth(1200);
        stage.setHeight(800);
        stage.centerOnScreen();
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
        if (mainScene == null) {
            mainScene = new Scene(root, 1200, 800);
            applyTheme(mainScene);
            stage.setScene(mainScene);
        } else {
            mainScene.setRoot(root);
            applyTheme(mainScene);
        }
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
        if (mainScene == null) {
            mainScene = new Scene(root, 1200, 800);
            applyTheme(mainScene);
            stage.setScene(mainScene);
        } else {
            mainScene.setRoot(root);
            applyTheme(mainScene);
        }
        stage.setTitle(project.getTitle() + " — Wrid");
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
        Button findReplace = new Button("Find / Replace"); findReplace.setOnAction(e -> showFindReplace());
        goalButton = new Button("Writing goal"); goalButton.setOnAction(e -> showWritingGoalDialog());
        Button layout = new Button("Book layout"); layout.setOnAction(e -> showLayoutDialog());
        MenuButton export = new MenuButton("Export");
        MenuItem pdf = new MenuItem("Export as PDF…"); pdf.setOnAction(e -> exportPdf());
        MenuItem docx = new MenuItem("Export as Word (.docx)…"); docx.setOnAction(e -> exportDocx());
        MenuItem epub = new MenuItem("Export as EPUB…"); epub.setOnAction(e -> exportEpub());
        MenuItem txt = new MenuItem("Export as plain text…"); txt.setOnAction(e -> exportText());
        export.getItems().addAll(pdf, docx, epub, new SeparatorMenuItem(), txt);
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(12, logo, new Separator(), book, spacer, findReplace, goalButton, layout, export, themeButton, save);
        bar.setAlignment(Pos.CENTER_LEFT); bar.setPadding(new Insets(12, 20, 12, 20)); bar.getStyleClass().add("topbar");
        return bar;
    }

    private VBox buildSidebar() {
        Label heading = new Label("YOUR BOOK"); heading.getStyleClass().add("section-label");
        Button metadata = sidebarButton("Book details"); metadata.setOnAction(e -> showMetadata());
        Label structure = new Label("MANUSCRIPT"); structure.getStyleClass().add("section-label");
        Button add = sidebarButton("+  Add chapter"); add.setOnAction(e -> addChapter());
        Button rename = sidebarButton("Rename selected chapter"); rename.setOnAction(e -> renameChapter());
        Button moveUp = sidebarButton("Move chapter up"); moveUp.setOnAction(e -> moveChapter(-1));
        Button moveDown = sidebarButton("Move chapter down"); moveDown.setOnAction(e -> moveChapter(1));
        Button delete = sidebarButton("Delete selected chapter"); delete.setOnAction(e -> deleteChapter());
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
        VBox side = new VBox(8, heading, metadata, structure, add, rename, moveUp, moveDown, delete, chapterList, pages, titlePage, copyright, contents, new Separator(), back);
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
                saveProject(); e.consume();
            } else if (e.isControlDown() && e.getCode() == KeyCode.F) {
                showFindReplace(); e.consume();
            } else if (e.isControlDown() && e.getCode() == KeyCode.H) {
                showFindReplace(); e.consume();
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
        // Keep the native HTMLEditor toolbar as the only formatting toolbar.
        // Install WebView-level keyboard handling after JavaFX has created its
        // internal editor document and toolbar.
        Platform.runLater(this::installWebEditorKeyboardSupport);
        VBox area = new VBox(14, mode, chapterTitle, editor, hint);
        area.setPadding(new Insets(34, 7, 22, 42)); area.getStyleClass().add("writing-area");
        VBox.setVgrow(editor, Priority.ALWAYS);
        return area;
    }

    /**
     * Installs keyboard behaviour inside HTMLEditor's actual WebView.
     *
     * Ctrl+Z is handled in the editable document (including the editor iframe),
     * because JavaFX Scene key handlers do not reliably receive keys consumed
     * by WebView's content editor.
     *
     * Font type-ahead is attached to the font-family select control itself.
     * Typing a letter while that dropdown has focus jumps to the first matching
     * font option and never inserts the letter into manuscript content.
     */
    private void installWebEditorKeyboardSupport() {
        if (editor == null) return;
        javafx.scene.Node node = editor.lookup(".web-view");
        if (!(node instanceof WebView webView)) {
            // HTMLEditor creates its WebView during layout; retry once the
            // editor has completed the next JavaFX pulse.
            Platform.runLater(this::installWebEditorKeyboardSupport);
            return;
        }

        var engine = webView.getEngine();
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                installEditorDocumentScripts(webView);
            }
        });
        if (engine.getLoadWorker().getState() == Worker.State.SUCCEEDED) {
            installEditorDocumentScripts(webView);
        }
    }

    private void installEditorDocumentScripts(WebView webView) {
        String script = """
            (function () {
              if (window.__wridKeyboardSupportInstalled) return;
              window.__wridKeyboardSupportInstalled = true;

              function installOnDocument(doc) {
                if (!doc || doc.__wridKeyboardSupportInstalled) return;
                doc.__wridKeyboardSupportInstalled = true;

                // Undo must operate on the active editable document, not on the
                // JavaFX Scene. This preserves the editor's native undo stack.
                doc.addEventListener('keydown', function (event) {
                  var key = (event.key || '').toLowerCase();
                  if ((event.ctrlKey || event.metaKey) && key === 'z') {
                    event.preventDefault();
                    event.stopImmediatePropagation();
                    try {
                      doc.execCommand('undo', false, null);
                    } catch (ignored) { }
                    return;
                  }
                  if ((event.ctrlKey || event.metaKey) && key === 'y') {
                    event.preventDefault();
                    event.stopImmediatePropagation();
                    try {
                      doc.execCommand('redo', false, null);
                    } catch (ignored) { }
                  }
                }, true);

                // The font-family control is a native HTML select in the
                // HTMLEditor toolbar. Handle keys only while that select owns
                // focus, so normal manuscript typing remains untouched.
                var prefix = '';
                var prefixTimer = null;
                function attachFontSelect(select) {
                  if (select.__wridTypeAhead) return;
                  var options = Array.prototype.slice.call(select.options || []);
                  if (!options.some(function (o) {
                    return /^(Arial|Amiri|Calibri|Cambria|Georgia|Times|Verdana|Tahoma|Courier|Palatino|Liberation|Lora)/i.test(o.text.trim());
                  })) return;

                  select.__wridTypeAhead = true;
                  select.addEventListener('keydown', function (event) {
                    if (event.ctrlKey || event.altKey || event.metaKey) return;
                    var key = event.key || '';
                    if (!/^[a-z0-9]$/i.test(key)) return;

                    event.preventDefault();
                    event.stopImmediatePropagation();

                    prefix += key.toLowerCase();
                    if (prefixTimer) clearTimeout(prefixTimer);
                    prefixTimer = setTimeout(function () { prefix = ''; }, 900);

                    var list = Array.prototype.slice.call(select.options || []);
                    var start = Math.max(0, select.selectedIndex + 1);
                    var match = -1;
                    for (var i = 0; i < list.length; i++) {
                      var index = (start + i) % list.length;
                      if ((list[index].text || '').trim().toLowerCase().startsWith(prefix)) {
                        match = index;
                        break;
                      }
                    }
                    if (match < 0 && prefix.length > 1) {
                      prefix = key.toLowerCase();
                      for (var j = 0; j < list.length; j++) {
                        if ((list[j].text || '').trim().toLowerCase().startsWith(prefix)) {
                          match = j;
                          break;
                        }
                      }
                    }
                    if (match >= 0) {
                      select.selectedIndex = match;
                      select.dispatchEvent(new Event('change', { bubbles: true }));
                    }
                  }, true);
                }

                function scan() {
                  Array.prototype.forEach.call(doc.querySelectorAll('select'), attachFontSelect);
                }
                scan();
                try {
                  new MutationObserver(scan).observe(doc.documentElement, {
                    childList: true, subtree: true
                  });
                } catch (ignored) { }

                // HTMLEditor may host its editable surface in a same-origin
                // iframe. Install undo handling there as well.
                Array.prototype.forEach.call(doc.querySelectorAll('iframe'), function (frame) {
                  try {
                    installOnDocument(frame.contentDocument);
                  } catch (ignored) { }
                });
              }

              installOnDocument(document);
              Array.prototype.forEach.call(document.querySelectorAll('iframe'), function (frame) {
                try { installOnDocument(frame.contentDocument); } catch (ignored) { }
              });
            })();
            """;
        try {
            webView.getEngine().executeScript(script);
        } catch (RuntimeException ignored) {
            // The WebView may still be navigating; its load-worker listener
            // will invoke this method again when the document is ready.
        }
    }

    private HBox buildStatusBar() {
        status = new Label("Ready"); wordCount = new Label("0 words");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        statisticsLabel = new Label("Book: 0 words · 0 characters · 0 min read");
        goalLabel = new Label("Today: 0 / 500 words");
        goalProgress = new ProgressBar(0); goalProgress.setPrefWidth(110);
        HBox bar = new HBox(14, status, spacer, statisticsLabel, new Separator(), goalLabel, goalProgress, wordCount);
        bar.setAlignment(Pos.CENTER_LEFT); bar.setPadding(new Insets(8, 18, 8, 18)); bar.getStyleClass().add("statusbar");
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

    private void renameChapter() {
        Chapter chapter = currentChapter();
        if (chapter == null) return;
        TextInputDialog dialog = new TextInputDialog(chapter.getTitle());
        dialog.setTitle("Rename chapter"); dialog.setHeaderText("Rename selected chapter"); dialog.setContentText("Chapter title:");
        dialog.showAndWait().ifPresent(value -> {
            if (!value.isBlank()) {
                chapter.setTitle(value.trim());
                if (chapterTitle != null) chapterTitle.setText(value.trim());
                refreshChapterListSelection(); scheduleSave();
            }
        });
    }

    private void moveChapter(int direction) {
        Chapter chapter = currentChapter();
        if (chapter == null) return;
        flushCurrentEditor();
        int index = project.getChapters().indexOf(chapter);
        int target = index + direction;
        if (target < 0 || target >= project.getChapters().size()) return;
        java.util.Collections.swap(project.getChapters(), index, target);
        refreshChapterList(); chapterList.getSelectionModel().select(chapter);
        saveProject();
    }

    private void deleteChapter() {
        Chapter chapter = currentChapter();
        if (chapter == null) return;
        if (project.getChapters().size() <= 1) {
            new Alert(Alert.AlertType.INFORMATION, "A book must contain at least one chapter.", ButtonType.OK).showAndWait();
            return;
        }
        ButtonType deleteButton = new ButtonType("Delete", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete ‘" + chapter.getTitle() + "’? This cannot be undone.", ButtonType.CANCEL, deleteButton);
        confirm.setTitle("Delete chapter"); confirm.setHeaderText("Delete selected chapter?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != deleteButton) return;
        int index = project.getChapters().indexOf(chapter);
        project.getChapters().remove(chapter);
        refreshChapterList();
        int next = Math.min(index, project.getChapters().size() - 1);
        chapterList.getSelectionModel().select(next);
        selectChapter(project.getChapters().get(next)); saveProject();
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

    private void showFindReplace() {
        if (currentPage != null && !currentPage.isBlank()) {
            new Alert(Alert.AlertType.INFORMATION, "Select a manuscript chapter before using Find and Replace.", ButtonType.OK).showAndWait();
            return;
        }
        flushCurrentEditor();
        Dialog<Void> dialog = new Dialog<>(); dialog.setTitle("Find and Replace");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        TextField find = new TextField(); find.setPromptText("Text to find");
        TextField replace = new TextField(); replace.setPromptText("Replace with");
        Label result = new Label("Search in the current chapter.");
        Button next = new Button("Find next");
        Button replaceOne = new Button("Replace");
        Button replaceAll = new Button("Replace all");
        next.setOnAction(e -> {
            boolean found = runEditorSearch(find.getText(), null, false, false);
            result.setText(found ? "Match found." : "No further match found.");
        });
        replaceOne.setOnAction(e -> {
            boolean found = runEditorSearch(find.getText(), replace.getText(), true, false);
            result.setText(found ? "Current match replaced." : "No match found.");
            if (found) { syncCurrentChapterFromEditor(); updateCounts(); scheduleSave(); }
        });
        replaceAll.setOnAction(e -> {
            int count = replaceAllInEditor(find.getText(), replace.getText());
            result.setText(count + (count == 1 ? " occurrence replaced." : " occurrences replaced."));
            if (count > 0) { syncCurrentChapterFromEditor(); updateCounts(); scheduleSave(); }
        });
        GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(12));
        grid.addRow(0, new Label("Find"), find); grid.addRow(1, new Label("Replace"), replace);
        HBox buttons = new HBox(8, next, replaceOne, replaceAll); grid.add(buttons, 1, 2); grid.add(result, 1, 3);
        dialog.getDialogPane().setContent(grid); dialog.show();
    }

    private boolean runEditorSearch(String query, String replacement, boolean replaceCurrent, boolean all) {
        if (query == null || query.isEmpty() || editor == null) return false;
        javafx.scene.Node node = editor.lookup(".web-view");
        if (!(node instanceof WebView webView)) return false;
        String q = new com.google.gson.Gson().toJson(query);
        String r = replacement == null ? "null" : new com.google.gson.Gson().toJson(replacement);
        Object result = webView.getEngine().executeScript("(function(){var q=" + q + ",r=" + r + ";" +
            "var docs=[document];Array.prototype.forEach.call(document.querySelectorAll('iframe'),function(f){try{docs.push(f.contentDocument)}catch(e){}});" +
            "for(var i=0;i<docs.length;i++){var d=docs[i],w=d.defaultView||window;try{if(w.find(q,false,false,true,false,false,false)){" +
            (replaceCurrent ? "d.execCommand('insertText',false,r);" : "") + "return true;}}catch(e){}}return false;})()");
        return Boolean.TRUE.equals(result);
    }

    private int replaceAllInEditor(String query, String replacement) {
        if (query == null || query.isEmpty() || editor == null) return 0;
        javafx.scene.Node node = editor.lookup(".web-view");
        if (!(node instanceof WebView webView)) return 0;
        String q = new com.google.gson.Gson().toJson(query);
        String r = new com.google.gson.Gson().toJson(replacement == null ? "" : replacement);
        Object result = webView.getEngine().executeScript("(function(){var q=" + q + ",r=" + r + ",n=0;" +
            "var docs=[document];Array.prototype.forEach.call(document.querySelectorAll('iframe'),function(f){try{docs.push(f.contentDocument)}catch(e){}});" +
            "for(var i=0;i<docs.length;i++){var d=docs[i],w=d.defaultView||window,guard=0;try{while(guard++<10000&&w.find(q,false,false,true,false,false,false)){d.execCommand('insertText',false,r);n++;}}catch(e){}}return n;})() ");
        return result instanceof Number ? ((Number) result).intValue() : 0;
    }

    private void showWritingGoalDialog() {
        TextInputDialog dialog = new TextInputDialog(Integer.toString(project.getDailyWordGoal()));
        dialog.setTitle("Daily writing goal"); dialog.setHeaderText("Set your daily word target");
        dialog.setContentText("Words per day:");
        dialog.showAndWait().ifPresent(value -> {
            try {
                int goal = Integer.parseInt(value.trim());
                if (goal < 1 || goal > 100000) throw new NumberFormatException();
                project.setDailyWordGoal(goal); updateCounts(); saveProject();
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.WARNING, "Enter a whole number between 1 and 100,000.", ButtonType.OK).showAndWait();
            }
        });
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

    private void showLayoutDialog() {
        BookLayout layout = project.getLayout();
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Book layout and typography");
        dialog.setHeaderText("Choose how your book should look when published");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<String> pageSize = new ComboBox<>();
        pageSize.getItems().addAll("A5", "A4", "Letter", "6 × 9 in");
        pageSize.setValue(layout.getPageSize()); pageSize.setMaxWidth(Double.MAX_VALUE);
        ComboBox<String> font = new ComboBox<>();
        font.getItems().addAll("Georgia", "Garamond", "Times New Roman", "Arial", "Calibri");
        font.setEditable(true); font.setValue(layout.getBodyFont()); font.setMaxWidth(Double.MAX_VALUE);
        Spinner<Double> fontSize = decimalSpinner(8, 24, layout.getFontSize(), 0.5);
        Spinner<Double> lineSpacing = decimalSpinner(1, 2.5, layout.getLineSpacing(), 0.05);
        Spinner<Double> paragraphSpacing = decimalSpinner(0, 30, layout.getParagraphSpacing(), 1);
        Spinner<Double> indent = decimalSpinner(0, 25, layout.getFirstLineIndent(), 0.5);
        Spinner<Double> top = decimalSpinner(5, 60, layout.getMarginTop(), 1);
        Spinner<Double> bottom = decimalSpinner(5, 60, layout.getMarginBottom(), 1);
        Spinner<Double> left = decimalSpinner(5, 60, layout.getMarginLeft(), 1);
        Spinner<Double> right = decimalSpinner(5, 60, layout.getMarginRight(), 1);
        CheckBox pageNumbers = new CheckBox("Show page numbers"); pageNumbers.setSelected(layout.isPageNumbers());
        CheckBox runningHeader = new CheckBox("Show book title in running header"); runningHeader.setSelected(layout.isRunningHeader());

        GridPane grid = new GridPane(); grid.setHgap(14); grid.setVgap(10); grid.setPadding(new Insets(16));
        int row = 0;
        grid.addRow(row++, new Label("Page size"), pageSize);
        grid.addRow(row++, new Label("Body font"), font);
        grid.addRow(row++, new Label("Font size (pt)"), fontSize);
        grid.addRow(row++, new Label("Line spacing"), lineSpacing);
        grid.addRow(row++, new Label("Paragraph spacing (pt)"), paragraphSpacing);
        grid.addRow(row++, new Label("First-line indent (mm)"), indent);
        grid.addRow(row++, new Label("Top margin (mm)"), top);
        grid.addRow(row++, new Label("Bottom margin (mm)"), bottom);
        grid.addRow(row++, new Label("Left margin (mm)"), left);
        grid.addRow(row++, new Label("Right margin (mm)"), right);
        grid.add(pageNumbers, 1, row++); grid.add(runningHeader, 1, row);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(460);
        dialog.showAndWait().filter(result -> result == ButtonType.OK).ifPresent(result -> {
            layout.setPageSize(pageSize.getValue());
            layout.setBodyFont(font.getEditor().getText().isBlank() ? font.getValue() : font.getEditor().getText());
            layout.setFontSize(fontSize.getValue()); layout.setLineSpacing(lineSpacing.getValue());
            layout.setParagraphSpacing(paragraphSpacing.getValue()); layout.setFirstLineIndent(indent.getValue());
            layout.setMarginTop(top.getValue()); layout.setMarginBottom(bottom.getValue());
            layout.setMarginLeft(left.getValue()); layout.setMarginRight(right.getValue());
            layout.setPageNumbers(pageNumbers.isSelected()); layout.setRunningHeader(runningHeader.isSelected());
            saveProject();
        });
    }

    private Spinner<Double> decimalSpinner(double min, double max, double value, double step) {
        Spinner<Double> spinner = new Spinner<>();
        spinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(min, max, value, step));
        spinner.setEditable(true); spinner.setPrefWidth(150); return spinner;
    }

    private void exportPdf() {
        exportFile("Export print-ready PDF", ".pdf", "PDF document", (path) -> BookExporter.exportPdf(project, path));
    }

    private void exportDocx() {
        exportFile("Export editable Word document", ".docx", "Word document", (path) -> BookExporter.exportDocx(project, path));
    }

    private void exportEpub() {
        exportFile("Export EPUB ebook", ".epub", "EPUB ebook", (path) -> BookExporter.exportEpub(project, path));
    }

    @FunctionalInterface private interface ExportAction { void export(Path path) throws IOException; }

    private void exportFile(String title, String extension, String description, ExportAction action) {
        flushCurrentEditor();
        FileChooser chooser = new FileChooser(); chooser.setTitle(title);
        chooser.setInitialFileName(safeName(project.getTitle()) + extension);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(description, "*" + extension));
        java.io.File selected = chooser.showSaveDialog(stage);
        if (selected == null) return;
        Path path = selected.toPath();
        if (!path.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(extension))
            path = path.resolveSibling(path.getFileName() + extension);
        try { action.export(path); status.setText("Exported " + description); }
        catch (Exception ex) { error("Export failed", ex); }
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
        if (wordCount == null || editor == null || project == null) return;
        String chapterText = currentPage.isBlank() ? plainTextFromHtml(editor.getHtmlText()).trim() : "";
        int chapterWords = countWords(chapterText);
        int totalWords = 0, totalCharacters = 0;
        for (Chapter chapter : project.getChapters()) {
            String content = chapter.getText() == null ? "" : chapter.getText();
            totalWords += countWords(content);
            totalCharacters += content.length();
        }
        wordCount.setText(chapterWords + (chapterWords == 1 ? " word" : " words") + " in chapter");
        int minutes = (int) Math.ceil(totalWords / 200.0);
        if (statisticsLabel != null) statisticsLabel.setText("Book: " + totalWords + " words · " + totalCharacters + " characters · " + minutes + " min read");
        trackDailyWriting(totalWords);
        if (goalLabel != null) goalLabel.setText("Today: " + project.getDailyWordsWritten() + " / " + project.getDailyWordGoal());
        if (goalProgress != null) goalProgress.setProgress(Math.min(1.0, project.getDailyWordsWritten() / (double) Math.max(1, project.getDailyWordGoal())));
    }

    private int countWords(String text) {
        String trimmed = text == null ? "" : text.trim();
        return trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
    }

    private void trackDailyWriting(int currentTotal) {
        String today = java.time.LocalDate.now().toString();
        if (project.getDailyTrackingDate() == null || project.getDailyTrackingDate().isBlank()) {
            project.setDailyTrackingDate(today);
            project.setLastTrackedTotalWords(currentTotal);
            return;
        }
        if (!today.equals(project.getDailyTrackingDate())) {
            project.setDailyTrackingDate(today); project.setDailyWordsWritten(0);
            project.setLastTrackedTotalWords(currentTotal); return;
        }
        int previous = project.getLastTrackedTotalWords();
        if (previous == 0 && project.getDailyWordsWritten() == 0 && currentTotal > 0) {
            project.setLastTrackedTotalWords(currentTotal);
            return;
        }
        if (currentTotal > previous) project.setDailyWordsWritten(project.getDailyWordsWritten() + currentTotal - previous);
        project.setLastTrackedTotalWords(currentTotal);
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
