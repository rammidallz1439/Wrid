package com.wrid.export;

import com.wrid.model.BookLayout;
import com.wrid.model.BookProject;
import com.wrid.model.Chapter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.poi.xwpf.usermodel.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.TextNode;
import org.jsoup.safety.Safelist;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Export helpers for print-ready PDF, editable DOCX and EPUB 3 packages. */
public final class BookExporter {
    private BookExporter() {}

    public static void exportPdf(BookProject book, Path destination) throws IOException {
        BookLayout layout = book.getLayout();
        PDRectangle pageSize = pageSize(layout.getPageSize());
        float left = mm(layout.getMarginLeft()), right = mm(layout.getMarginRight());
        float top = mm(layout.getMarginTop()), bottom = mm(layout.getMarginBottom());
        float fontSize = (float) layout.getFontSize();
        try (PDDocument doc = new PDDocument()) {
            PDFont bodyFont = loadPdfFont(doc, false);
            PDFont boldFont = loadPdfFont(doc, true);
            PdfWriter writer = new PdfWriter(doc, pageSize, left, right, top, bottom,
                    bodyFont, boldFont, fontSize, (float) layout.getLineSpacing(),
                    (float) layout.getParagraphSpacing(), layout.isPageNumbers(),
                    layout.isRunningHeader() ? book.getTitle() : "");
            writer.paragraph(book.getTitle(), true, 20, 0);
            if (!blank(book.getAuthor())) writer.paragraph(book.getAuthor(), false, 13, 0);
            writer.newPage();
            writer.paragraph("Copyright", true, 15, 0);
            String copyright = blank(book.getCopyright())
                    ? "Copyright © " + java.time.Year.now().getValue() + " " + book.getAuthor() + "\n\nAll rights reserved."
                    : book.getCopyright();
            writer.text(copyright);
            writer.newPage();
            writer.paragraph("Contents", true, 17, 0);
            for (int i = 0; i < book.getChapters().size(); i++) writer.paragraph((i + 1) + ".  " + book.getChapters().get(i).getTitle(), false, fontSize, 0);
            for (Chapter chapter : book.getChapters()) {
                writer.newPage();
                writer.paragraph(chapter.getTitle(), true, 17, 0);
                writer.text(chapterText(chapter));
            }
            writer.finish();
            doc.save(destination.toFile());
        }
    }

    public static void exportDocx(BookProject book, Path destination) throws IOException {
        BookLayout layout = book.getLayout();
        try (XWPFDocument doc = new XWPFDocument(); OutputStream out = Files.newOutputStream(destination)) {
            CTSectPr sect = doc.getDocument().getBody().isSetSectPr()
                    ? doc.getDocument().getBody().getSectPr() : doc.getDocument().getBody().addNewSectPr();
            CTPageSz size = sect.isSetPgSz() ? sect.getPgSz() : sect.addNewPgSz();
            PDRectangle rect = pageSize(layout.getPageSize());
            size.setW(java.math.BigInteger.valueOf(Math.round(rect.getWidth() * 20)));
            size.setH(java.math.BigInteger.valueOf(Math.round(rect.getHeight() * 20)));
            CTPageMar margins = sect.isSetPgMar() ? sect.getPgMar() : sect.addNewPgMar();
            margins.setTop(BigIntegerValue.mm(layout.getMarginTop())); margins.setBottom(BigIntegerValue.mm(layout.getMarginBottom()));
            margins.setLeft(BigIntegerValue.mm(layout.getMarginLeft())); margins.setRight(BigIntegerValue.mm(layout.getMarginRight()));

            XWPFParagraph title = doc.createParagraph(); title.setAlignment(ParagraphAlignment.CENTER);
            title.setSpacingAfter(360); addRun(title, book.getTitle(), true, 24, layout.getBodyFont());
            if (!blank(book.getAuthor())) { XWPFParagraph author = doc.createParagraph(); author.setAlignment(ParagraphAlignment.CENTER); addRun(author, book.getAuthor(), false, 14, layout.getBodyFont()); }
            doc.createParagraph().setPageBreak(true);
            XWPFParagraph cp = doc.createParagraph(); addRun(cp, "Copyright", true, 16, layout.getBodyFont());
            String copyright = blank(book.getCopyright()) ? "Copyright © " + java.time.Year.now().getValue() + " " + book.getAuthor() + "\n\nAll rights reserved." : book.getCopyright();
            addPlainParagraphs(doc, copyright, layout);
            doc.createParagraph().setPageBreak(true);
            XWPFParagraph toc = doc.createParagraph(); addRun(toc, "Contents", true, 18, layout.getBodyFont());
            for (int i = 0; i < book.getChapters().size(); i++) { XWPFParagraph p = doc.createParagraph(); addRun(p, (i + 1) + ".  " + book.getChapters().get(i).getTitle(), false, (int) layout.getFontSize(), layout.getBodyFont()); }
            for (Chapter chapter : book.getChapters()) {
                doc.createParagraph().setPageBreak(true);
                XWPFParagraph heading = doc.createParagraph(); heading.setStyle("Heading1"); addRun(heading, chapter.getTitle(), true, 18, layout.getBodyFont());
                addHtmlParagraphs(doc, chapter, layout);
            }
            doc.write(out);
        }
    }

    public static void exportEpub(BookProject book, Path destination) throws IOException {
        String id = UUID.randomUUID().toString();
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(destination), StandardCharsets.UTF_8)) {
            ZipEntry mime = new ZipEntry("mimetype"); mime.setMethod(ZipEntry.STORED); byte[] mimeBytes = "application/epub+zip".getBytes(StandardCharsets.US_ASCII);
            mime.setSize(mimeBytes.length); CRC32 crc = new CRC32(); crc.update(mimeBytes); mime.setCrc(crc.getValue()); zip.putNextEntry(mime); zip.write(mimeBytes); zip.closeEntry();
            put(zip, "META-INF/container.xml", "<?xml version=\"1.0\"?><container version=\"1.0\" xmlns=\"urn:oasis:names:tc:opendocument:xmlns:container\"><rootfiles><rootfile full-path=\"OEBPS/content.opf\" media-type=\"application/oebps-package+xml\"/></rootfiles></container>");
            StringBuilder manifest = new StringBuilder(); StringBuilder spine = new StringBuilder(); StringBuilder nav = new StringBuilder("<ol>");
            List<String> files = new ArrayList<>();
            files.add("title.xhtml"); files.add("copyright.xhtml"); files.add("contents.xhtml");
            for (int i = 0; i < book.getChapters().size(); i++) files.add("chapter" + (i + 1) + ".xhtml");
            for (int i = 0; i < files.size(); i++) {
                String file = files.get(i), itemId = "item" + i;
                manifest.append("<item id=\"").append(itemId).append("\" href=\"").append(file).append("\" media-type=\"application/xhtml+xml\"/>");
                spine.append("<itemref idref=\"").append(itemId).append("\"/>");
                String label = i == 0 ? "Title" : i == 1 ? "Copyright" : i == 2 ? "Contents" : book.getChapters().get(i - 3).getTitle();
                nav.append("<li><a href=\"").append(file).append("\">").append(xml(label)).append("</a></li>");
                String body;
                if (i == 0) body = "<h1>" + xml(book.getTitle()) + "</h1><p>" + xml(book.getAuthor()) + "</p>";
                else if (i == 1) body = "<h1>Copyright</h1><p>" + xml(blank(book.getCopyright()) ? "Copyright © " + java.time.Year.now().getValue() + " " + book.getAuthor() + "\n\nAll rights reserved." : book.getCopyright()).replace("\n", "</p><p>") + "</p>";
                else if (i == 2) { StringBuilder c = new StringBuilder("<h1>Contents</h1><ol>"); for (Chapter chapter : book.getChapters()) c.append("<li>").append(xml(chapter.getTitle())).append("</li>"); body = c.append("</ol>").toString(); }
                else { Chapter chapter = book.getChapters().get(i - 3); body = "<h1>" + xml(chapter.getTitle()) + "</h1>" + safeChapterHtml(chapter); }
                put(zip, "OEBPS/" + file, xhtml(label, body));
            }
            nav.append("</ol>");
            put(zip, "OEBPS/nav.xhtml", "<?xml version=\"1.0\" encoding=\"utf-8\"?><html xmlns=\"http://www.w3.org/1999/xhtml\" xmlns:epub=\"http://www.idpf.org/2007/ops\"><head><title>Contents</title></head><body><nav epub:type=\"toc\"><h1>Contents</h1>" + nav + "</nav></body></html>");
            put(zip, "OEBPS/style.css", "body{font-family:serif;line-height:1.4;margin:5%;}h1{text-align:center;margin:2em 0;}p{margin:0 0 0.8em;text-indent:1.2em;} ");
            manifest.append("<item id=\"nav\" href=\"nav.xhtml\" media-type=\"application/xhtml+xml\" properties=\"nav\"/><item id=\"css\" href=\"style.css\" media-type=\"text/css\"/>");
            String opf = "<?xml version=\"1.0\" encoding=\"utf-8\"?><package xmlns=\"http://www.idpf.org/2007/opf\" version=\"3.0\" unique-identifier=\"bookid\"><metadata xmlns:dc=\"http://purl.org/dc/elements/1.1/\"><dc:identifier id=\"bookid\">" + id + "</dc:identifier><dc:title>" + xml(book.getTitle()) + "</dc:title><dc:creator>" + xml(book.getAuthor()) + "</dc:creator><dc:language>" + xml(blank(book.getLanguage()) ? "en" : book.getLanguage()) + "</dc:language><meta property=\"dcterms:modified\">" + java.time.OffsetDateTime.now(java.time.ZoneOffset.UTC).withNano(0) + "</meta></metadata><manifest>" + manifest + "</manifest><spine>" + spine + "</spine></package>";
            put(zip, "OEBPS/content.opf", opf);
        }
    }

    private static void addHtmlParagraphs(XWPFDocument doc, Chapter chapter, BookLayout layout) {
        String html = chapter.getHtmlContent();
        if (html == null || html.isBlank()) { addPlainParagraphs(doc, chapter.getText(), layout); return; }
        org.jsoup.nodes.Document parsed = Jsoup.parse(html);
        Element body = parsed.body();
        for (Node node : body.childNodes()) {
            if (node instanceof Element element && element.tagName().equalsIgnoreCase("br")) {
                doc.createParagraph();
            } else {
                XWPFParagraph paragraph = doc.createParagraph();
                paragraph.setSpacingAfter((int) (layout.getParagraphSpacing() * 20));
                paragraph.setIndentationFirstLine((int) (layout.getFirstLineIndent() * 56.7));
                paragraph.setSpacingBetween(layout.getLineSpacing());
                addInlineRuns(paragraph, node, false, false, false, layout);
            }
        }
    }

    private static void addInlineRuns(XWPFParagraph paragraph, Node node, boolean bold, boolean italic,
                                      boolean underline, BookLayout layout) {
        if (node instanceof TextNode textNode) {
            String value = textNode.getWholeText();
            if (!value.isEmpty()) {
                XWPFRun run = paragraph.createRun(); run.setText(value); run.setBold(bold);
                run.setItalic(italic); run.setUnderline(underline ? UnderlinePatterns.SINGLE : UnderlinePatterns.NONE);
                run.setFontFamily(layout.getBodyFont()); run.setFontSize((int) layout.getFontSize());
            }
            return;
        }
        if (node instanceof Element element) {
            String tag = element.tagName().toLowerCase(Locale.ROOT);
            if (tag.equals("br")) { paragraph.createRun().addBreak(); return; }
            boolean nextBold = bold || tag.equals("b") || tag.equals("strong");
            boolean nextItalic = italic || tag.equals("i") || tag.equals("em");
            boolean nextUnderline = underline || tag.equals("u");
            for (Node child : element.childNodes()) addInlineRuns(paragraph, child, nextBold, nextItalic, nextUnderline, layout);
        }
    }

    private static void addPlainParagraphs(XWPFDocument doc, String text, BookLayout layout) {
        String[] paragraphs = (text == null ? "" : text).replace("\r", "").split("\\n");
        for (String line : paragraphs) {
            XWPFParagraph p = doc.createParagraph(); p.setSpacingAfter((int) (layout.getParagraphSpacing() * 20));
            p.setIndentationFirstLine((int) (layout.getFirstLineIndent() * 56.7));
            p.setSpacingBetween(layout.getLineSpacing());
            addRun(p, line, false, (int) layout.getFontSize(), layout.getBodyFont());
        }
    }
    private static void addRun(XWPFParagraph p, String text, boolean bold, int size, String font) {
        XWPFRun run = p.createRun(); run.setText(text == null ? "" : text); run.setBold(bold); run.setFontSize(size); run.setFontFamily(font);
    }
    private static String chapterText(Chapter chapter) {
        String html = chapter.getHtmlContent();
        if (html != null && !html.isBlank()) return Jsoup.parse(html).text();
        return chapter.getText() == null ? "" : chapter.getText();
    }
    private static String safeChapterHtml(Chapter chapter) {
        String html = chapter.getHtmlContent();
        if (html == null || html.isBlank()) return "<p>" + xml(chapter.getText()).replace("\n", "</p><p>") + "</p>";
        org.jsoup.safety.Safelist safe = Safelist.relaxed().addAttributes("a", "href");
        return Jsoup.clean(Jsoup.parse(html).body().html(), safe);
    }
    private static String xhtml(String title, String body) {
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?><html xmlns=\"http://www.w3.org/1999/xhtml\"><head><title>" + xml(title) + "</title><link rel=\"stylesheet\" type=\"text/css\" href=\"style.css\"/></head><body>" + body + "</body></html>";
    }
    private static void put(ZipOutputStream zip, String name, String value) throws IOException { zip.putNextEntry(new ZipEntry(name)); zip.write(value.getBytes(StandardCharsets.UTF_8)); zip.closeEntry(); }
    private static String xml(String value) { return (value == null ? "" : value).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;"); }
    private static boolean blank(String value) { return value == null || value.isBlank(); }
    private static float mm(double value) { return (float) (value * 72.0 / 25.4); }
    private static PDRectangle pageSize(String name) { return switch (name) { case "A4" -> PDRectangle.A4; case "Letter" -> PDRectangle.LETTER; case "6 × 9 in" -> new PDRectangle(432, 648); default -> new PDRectangle(420, 595); }; }
    private static PDFont loadPdfFont(PDDocument doc, boolean bold) throws IOException {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String[] paths = os.contains("win")
                ? new String[]{bold ? "C:/Windows/Fonts/arialbd.ttf" : "C:/Windows/Fonts/arial.ttf", bold ? "C:/Windows/Fonts/georgiab.ttf" : "C:/Windows/Fonts/georgia.ttf"}
                : new String[]{bold ? "/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf" : "/usr/share/fonts/truetype/dejavu/DejaVuSerif.ttf", "/usr/share/fonts/truetype/liberation2/LiberationSerif-Regular.ttf"};
        for (String path : paths) if (Files.isRegularFile(Path.of(path))) return PDType0Font.load(doc, Path.of(path).toFile());
        return new PDType1Font(bold ? Standard14Fonts.FontName.HELVETICA_BOLD : Standard14Fonts.FontName.HELVETICA);
    }

    private static final class BigIntegerValue { static java.math.BigInteger mm(double value) { return java.math.BigInteger.valueOf(Math.round(value * 56.7)); } }
    private static final class PdfWriter {
        final PDDocument doc; final PDRectangle size; final float left, right, top, bottom, fontSize, lineHeight, paragraphGap; final PDFont regular, bold; final boolean pageNumbers; final String header;
        PDPage page; PDPageContentStream stream; float y; int pageNo = 0;
        PdfWriter(PDDocument d, PDRectangle s, float l, float r, float t, float b, PDFont f, PDFont bf, float fs, float ls, float pg, boolean pn, String h) throws IOException { doc=d; size=s; left=l; right=r; top=t; bottom=b; regular=f; bold=bf; fontSize=fs; lineHeight=fs*ls; paragraphGap=pg; pageNumbers=pn; header=h; startPage(); }
        void startPage() throws IOException { page=new PDPage(size); doc.addPage(page); stream=new PDPageContentStream(doc,page); pageNo++; y=size.getHeight()-top; if (!header.isBlank()) drawHeader(); }
        void drawHeader() throws IOException { stream.beginText(); stream.setFont(regular, 8); stream.newLineAtOffset(left, size.getHeight()-top+10); stream.showText(header); stream.endText(); }
        void newPage() throws IOException { closePage(); startPage(); }
        void paragraph(String text, boolean isBold, float sizePt, float indent) throws IOException { if (text == null) return; float old = fontSize; float fs = sizePt > 0 ? sizePt : old; PDFont f = isBold ? bold : regular; for (String raw : text.split("\\n", -1)) { if (raw.isEmpty()) { y -= lineHeight; continue; } writeWrapped(raw, f, fs, indent); } y -= paragraphGap; }
        void text(String text) throws IOException { if (text == null) return; for (String p : text.replace("\r", "").split("\\n\\s*\\n")) paragraph(p, false, fontSize, 12); }
        void writeWrapped(String value, PDFont font, float fs, float indent) throws IOException { String[] words=value.split("\\s+"); StringBuilder line=new StringBuilder(); float available=size.getWidth()-left-right-indent; for (String word:words) { String candidate=line.isEmpty()?word:line+" "+word; float width=font.getStringWidth(candidate)*fs/1000f; if(width>available&&!line.isEmpty()){ drawLine(line.toString(),font,fs,indent); line.setLength(0); line.append(word); } else { if(!line.isEmpty())line.append(' '); line.append(word); } } if(!line.isEmpty())drawLine(line.toString(),font,fs,indent); }
        void drawLine(String line, PDFont font, float fs, float indent) throws IOException { if(y<bottom+lineHeight) { closePage(); startPage(); } stream.beginText(); stream.setFont(font,fs); stream.newLineAtOffset(left+indent,y); stream.showText(line); stream.endText(); y-=lineHeight; }
        void closePage() throws IOException { if(pageNumbers){ stream.beginText(); stream.setFont(regular,8); String n=Integer.toString(pageNo); stream.newLineAtOffset(size.getWidth()/2-3,bottom/2); stream.showText(n); stream.endText(); } stream.close(); }
        void finish() throws IOException { closePage(); }
    }
}
