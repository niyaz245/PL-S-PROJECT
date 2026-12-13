import java.util.*;
import java.io.*;

public class Code {

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader("input_1.md"));
        ArrayList<String> lines = new ArrayList<>();
        String rawInput;
        while ((rawInput = reader.readLine()) != null) {
            lines.add(rawInput);
        }
        reader.close();

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n<html>\n<head><meta charset=\"UTF-8\"><title>Converted Document</title></head>\n<body>\n");

        boolean inUl = false;
        boolean inOl = false;
        boolean inParagraph = false;
        ArrayList<String> paragraphBuffer = new ArrayList<>();

        int i = 0;
        while (i < lines.size()) {
            String rawLine = lines.get(i);
            String trimmed = rawLine.trim();

            if (trimmed.startsWith("```")) {
                if (inParagraph) { html.append(closeParagraph(paragraphBuffer)); inParagraph = false; }
                if (inUl) { html.append("</ul>\n"); inUl = false; }
                if (inOl) { html.append("</ol>\n"); inOl = false; }
                html.append("<pre><code>\n");
                i++;
                while (i < lines.size() && !lines.get(i).trim().startsWith("```")) {
                    html.append(escapeHtml(lines.get(i))).append("\n");
                    i++;
                }
                html.append("</code></pre>\n");
                i++;
                continue;
            }

            if (trimmed.equals("---")) {
                if (inParagraph) { html.append(closeParagraph(paragraphBuffer)); inParagraph = false; }
                if (inUl) { html.append("</ul>\n"); inUl = false; }
                if (inOl) { html.append("</ol>\n"); inOl = false; }
                html.append("<hr>\n");
                i++;
                continue;
            }

            if (trimmed.length() == 0) {
                if (inParagraph) { html.append(closeParagraph(paragraphBuffer)); inParagraph = false; }
                if (inUl) { html.append("</ul>\n"); inUl = false; }
                if (inOl) { html.append("</ol>\n"); inOl = false; }
                i++;
                continue;
            }

            int headingLevel = 0;
            int j = 0;
            while (j < trimmed.length() && trimmed.charAt(j) == '#') {
                headingLevel++;
                j++;
            }
            if (headingLevel >= 1 && headingLevel <= 6 && j < trimmed.length() && trimmed.charAt(j) == ' ') {
                if (inParagraph) { html.append(closeParagraph(paragraphBuffer)); inParagraph = false; }
                if (inUl) { html.append("</ul>\n"); inUl = false; }
                if (inOl) { html.append("</ol>\n"); inOl = false; }
                String headingText = trimmed.substring(j + 1);
                html.append("<h").append(headingLevel).append(">").append(parseInline(headingText)).append("</h").append(headingLevel).append(">\n");
                i++;
                continue;
            }

            if (trimmed.startsWith("> ")) {
                if (inParagraph) { html.append(closeParagraph(paragraphBuffer)); inParagraph = false; }
                if (inUl) { html.append("</ul>\n"); inUl = false; }
                if (inOl) { html.append("</ol>\n"); inOl = false; }
                html.append("<blockquote><p>").append(parseInline(trimmed.substring(2))).append("</p></blockquote>\n");
                i++;
                continue;
            }

            if (trimmed.startsWith("- ") || trimmed.startsWith("* ")) {
                if (inParagraph) { html.append(closeParagraph(paragraphBuffer)); inParagraph = false; }
                if (inOl) { html.append("</ol>\n"); inOl = false; }
                if (!inUl) { html.append("<ul>\n"); inUl = true; }
                html.append("  <li>").append(parseInline(trimmed.substring(2))).append("</li>\n");
                i++;
                continue;
            }

            if (isOrderedListItem(trimmed)) {
                if (inParagraph) { html.append(closeParagraph(paragraphBuffer)); inParagraph = false; }
                if (inUl) { html.append("</ul>\n"); inUl = false; }
                if (!inOl) { html.append("<ol>\n"); inOl = true; }
                int dotIndex = trimmed.indexOf('.');
                String itemText = trimmed.substring(dotIndex + 1).trim();
                html.append("  <li>").append(parseInline(itemText)).append("</li>\n");
                i++;
                continue;
            }

            if (inUl) { html.append("</ul>\n"); inUl = false; }
            if (inOl) { html.append("</ol>\n"); inOl = false; }
            paragraphBuffer.add(trimmed);
            inParagraph = true;
            i++;
        }

        if (inParagraph) html.append(closeParagraph(paragraphBuffer));
        if (inUl) html.append("</ul>\n");
        if (inOl) html.append("</ol>\n");

        html.append("</body>\n</html>\n");

        PrintWriter writer = new PrintWriter(new FileWriter("output_1.html"));
        writer.print(html.toString());
        writer.close();

        System.out.println(html.toString());
    }

    static boolean isOrderedListItem(String s) {
        int idx = 0;
        while (idx < s.length() && Character.isDigit(s.charAt(idx))) {
            idx++;
        }
        if (idx == 0) return false;
        if (idx < s.length() && s.charAt(idx) == '.') return true;
        return false;
    }

    static String closeParagraph(ArrayList<String> buffer) {
        StringBuilder sb = new StringBuilder();
        sb.append("<p>");
        for (int k = 0; k < buffer.size(); k++) {
            sb.append(parseInline(buffer.get(k)));
            if (k < buffer.size() - 1) sb.append(" ");
        }
        sb.append("</p>\n");
        buffer.clear();
        return sb.toString();
    }

    static String escapeHtml(String s) {
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < s.length(); k++) {
            char c = s.charAt(k);
            if (c == '<') sb.append("&lt;");
            else if (c == '>') sb.append("&gt;");
            else if (c == '&') sb.append("&amp;");
            else sb.append(c);
        }
        return sb.toString();
    }

    static String parseInline(String text) {
        String step1 = escapeHtml(text);
        String step2 = parseInlineCode(step1);
        String step3 = parseLinks(step2);
        String step4 = parseBoldItalic(step3);
        return step4;
    }

    static String parseInlineCode(String text) {
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < text.length()) {
            if (text.charAt(i) == '`') {
                int end = text.indexOf('`', i + 1);
                if (end != -1) {
                    String code = text.substring(i + 1, end);
                    result.append("<code>").append(code).append("</code>");
                    i = end + 1;
                    continue;
                }
            }
            result.append(text.charAt(i));
            i++;
        }
        return result.toString();
    }

    static String parseLinks(String text) {
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < text.length()) {
            if (text.charAt(i) == '[') {
                int closeBracket = text.indexOf(']', i + 1);
                if (closeBracket != -1 && closeBracket + 1 < text.length() && text.charAt(closeBracket + 1) == '(') {
                    int closeParen = text.indexOf(')', closeBracket + 2);
                    if (closeParen != -1) {
                        String anchorText = text.substring(i + 1, closeBracket);
                        String url = text.substring(closeBracket + 2, closeParen);
                        result.append("<a href=\"").append(url).append("\">").append(anchorText).append("</a>");
                        i = closeParen + 1;
                        continue;
                    }
                }
            }
            result.append(text.charAt(i));
            i++;
        }
        return result.toString();
    }

    static String parseBoldItalic(String text) {
        StringBuilder result = new StringBuilder();
        int i = 0;
        while (i < text.length()) {
            if (text.charAt(i) == '*' && i + 1 < text.length() && text.charAt(i + 1) == '*') {
                int end = text.indexOf("**", i + 2);
                if (end != -1) {
                    String inner = text.substring(i + 2, end);
                    result.append("<strong>").append(inner).append("</strong>");
                    i = end + 2;
                    continue;
                } else {
                    result.append("**");
                    i = i + 2;
                    continue;
                }
            }
            if (text.charAt(i) == '*') {
                int end = text.indexOf('*', i + 1);
                if (end != -1) {
                    String inner = text.substring(i + 1, end);
                    result.append("<em>").append(inner).append("</em>");
                    i = end + 1;
                    continue;
                } else {
                    result.append("*");
                    i++;
                    continue;
                }
            }
            result.append(text.charAt(i));
            i++;
        }
        return result.toString();
    }
}