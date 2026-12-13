
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {

    private static final int SUITE_SIZE = 10;
    private static final String FENCE = "```";

    private enum Kind { TITLE, GAP, BULLET, CITATION, DIVIDER, SNIPPET, TEXT }

    private record Token(String html, int next) { }

    private final List<String> lines;
    private final StringBuilder page = new StringBuilder();
    private int row = 0;

    private Main(List<String> lines) {
        this.lines = lines;
    }

    public static void main(String[] args) {
        for (int number = 1; number <= SUITE_SIZE; number++) {
            processCase(Path.of("tests", String.format("test_%02d", number)));
        }
    }

    private static void processCase(Path folder) {
        List<String> markdown;

        try {
            markdown = Files.readAllLines(folder.resolve("input.md"));
        } catch (IOException problem) {
            System.out.println("Ошибка чтения: " + problem.getMessage());
            return;
        }

        try {
            Files.writeString(folder.resolve("output.html"), new Main(markdown).build());
        } catch (IOException problem) {
            System.out.println("Ошибка записи: " + problem.getMessage());
        }
    }

    private String build() {
        emit("<!DOCTYPE html>");
        emit("<html>");
        emit("<head><meta charset=\"UTF-8\"><title>Converted Document</title></head>");
        emit("<body>");

        while (row < lines.size()) {
            switch (classify(lines.get(row))) {
                case TITLE -> consumeTitle();
                case GAP -> row++;
                case BULLET -> consumeBullets();
                case CITATION -> consumeCitation();
                case DIVIDER -> consumeDivider();
                case SNIPPET -> consumeSnippet();
                case TEXT -> consumeText();
            }
        }

        emit("</body>");
        emit("</html>");
        return page.toString();
    }

    private void emit(String fragment) {
        page.append(fragment).append('\n');
    }


    private static Kind classify(String line) {
        if (titleDepth(line) > 0) {
            return Kind.TITLE;
        }
        if (line.trim().isEmpty()) {
            return Kind.GAP;
        }
        if (isBullet(line)) {
            return Kind.BULLET;
        }
        if (isCitation(line)) {
            return Kind.CITATION;
        }
        if (line.stripTrailing().equals("---")) {
            return Kind.DIVIDER;
        }
        if (line.startsWith(FENCE) && line.indexOf(FENCE, FENCE.length()) < 0) {
            return Kind.SNIPPET;
        }
        return Kind.TEXT;
    }

    private static int titleDepth(String line) {
        int hashes = 0;

        while (hashes < line.length() && line.charAt(hashes) == '#') {
            hashes++;
        }

        boolean valid = hashes >= 1
                && hashes <= 6
                && line.startsWith(" ", hashes)
                && !line.substring(hashes + 1).isBlank();

        return valid ? hashes : 0;
    }

    private static boolean isBullet(String line) {
        boolean marked = line.startsWith("- ") || line.startsWith("* ");
        return marked && !line.substring(2).isBlank();
    }

    private static boolean isCitation(String line) {
        if (line.stripTrailing().equals(">")) {
            return true;
        }
        return line.startsWith("> ") && !line.substring(2).isBlank();
    }

    private boolean upcoming(Kind expected) {
        return row < lines.size() && classify(lines.get(row)) == expected;
    }


    private void consumeTitle() {
        String line = lines.get(row++);
        int depth = titleDepth(line);
        String caption = decorate(line.substring(depth).trim());

        emit("<h%d>%s</h%d>".formatted(depth, caption, depth));
    }

    private void consumeBullets() {
        emit("<ul>");

        while (upcoming(Kind.BULLET)) {
            String item = lines.get(row++).substring(2).trim();
            emit("  <li>" + decorate(item) + "</li>");
        }

        emit("</ul>");
    }

    private void consumeCitation() {
        StringBuilder body = new StringBuilder();
        StringBuilder pending = new StringBuilder();

        while (upcoming(Kind.CITATION)) {
            String payload = lines.get(row++).substring(1);

            if (payload.trim().isEmpty()) {
                flushParagraph(pending, body);
            } else {
                pending.append(payload.trim()).append(' ');
            }
        }

        flushParagraph(pending, body);

        if (!body.isEmpty()) {
            emit("<blockquote>" + body + "</blockquote>");
        }
    }

    private static void flushParagraph(StringBuilder pending, StringBuilder target) {
        if (pending.isEmpty()) {
            return;
        }

        target.append("<p>")
                .append(decorate(pending.toString().trim()))
                .append("</p>");
        pending.setLength(0);
    }

    private void consumeDivider() {
        emit("<hr>");
        row++;
    }

    private void consumeSnippet() {
        int first = ++row;

        while (row < lines.size() && !lines.get(row).stripTrailing().equals(FENCE)) {
            row++;
        }

        List<String> safe = lines.subList(first, row).stream()
                .map(Main::sanitize)
                .toList();

        emit("<pre><code>" + String.join("\n", safe) + "</code></pre>");
        row++;
    }

    private void consumeText() {
        StringBuilder words = new StringBuilder();

        while (upcoming(Kind.TEXT)) {
            words.append(lines.get(row++).trim()).append(' ');
        }

        emit("<p>" + decorate(words.toString().trim()) + "</p>");
    }


    private static String decorate(String text) {
        StringBuilder out = new StringBuilder();
        int at = 0;

        while (at < text.length()) {
            Token token = switch (text.charAt(at)) {
                case '*' -> text.startsWith("**", at)
                        ? wrapped(text, at, "**", "strong", true)
                        : wrapped(text, at, "*", "em", true);
                case '`' -> wrapped(text, at, "`", "code", false);
                case '[' -> hyperlink(text, at);
                default -> plain(text, at, 1);
            };

            out.append(token.html());
            at = token.next();
        }

        return out.toString();
    }

    private static Token plain(String text, int from, int length) {
        return new Token(sanitize(text.substring(from, from + length)), from + length);
    }

    private static Token wrapped(String text, int at, String mark, String tag, boolean tight) {
        int inner = at + mark.length();
        int end = text.indexOf(mark, inner);

        if (end < 0 || !acceptable(text.substring(inner, Math.max(inner, end)), tight)) {
            return plain(text, at, mark.length());
        }

        String html = "<" + tag + ">" + sanitize(text.substring(inner, end)) + "</" + tag + ">";
        return new Token(html, end + mark.length());
    }

    private static Token hyperlink(String text, int at) {
        int labelEnd = text.indexOf(']', at + 1);

        if (labelEnd < 0 || !text.startsWith("(", labelEnd + 1)) {
            return plain(text, at, 1);
        }

        int urlEnd = text.indexOf(')', labelEnd + 2);

        if (urlEnd < 0) {
            return plain(text, at, 1);
        }

        String label = text.substring(at + 1, labelEnd);
        String url = text.substring(labelEnd + 2, urlEnd);

        if (!acceptable(label, true) || !acceptable(url, true)) {
            return plain(text, at, 1);
        }

        String href = sanitize(url).replace("\"", "&quot;");
        return new Token("<a href=\"" + href + "\">" + sanitize(label) + "</a>", urlEnd + 1);
    }

    private static boolean acceptable(String content, boolean tight) {
        if (content.isBlank()) {
            return false;
        }
        return !tight || (!content.startsWith(" ") && !content.endsWith(" "));
    }

    private static String sanitize(String raw) {
        return raw.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}