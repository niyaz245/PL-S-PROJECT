# Markdown to HTML Converter

A Java program that converts Markdown (`input.md`) documents into HTML (`output.html`).

## Presentation and Video

- [Project presentation](https://docs.google.com/presentation/d/1cGr1ze82Rj-9FEJmisVFZ_pYU8ZnIlXa/edit?usp=sharing&ouid=113742001133448141583&rtpof=true&sd=true)
- [Project video](https://drive.google.com/file/d/1Gx0yNmdT0vIzuTpZmUaK81JDuwl_QLvx/view?usp=sharing)

## Overview

The program processes ten test folders in turn. For each one it reads `input.md`, converts it and writes a complete HTML document to `output.html`. If an input file cannot be opened, it prints a message and moves on to the next test.

### Supported syntax

| Markdown | HTML |
|---|---|
| `#` to `######` | `<h1>` to `<h6>` |
| `- item`, `* item` | `<ul><li>` |
| `> quote` | `<blockquote><p>` |
| `---` | `<hr>` |
| Triple-backtick fences | `<pre><code>` |
| `**bold**` | `<strong>` |
| `*italic*` | `<em>` |
| `` `code` `` | `<code>` |
| `[title](url)` | `<a href="url">` |
| Other text | `<p>` |

### Design

The work is split into three stages:

1. **Read:** `readDocument` loads the file into a list of lines.
2. **Render:** `renderDocument` identifies each block and passes it to a matching method, such as `renderList` or `renderQuote`. Text inside blocks goes through `convertInline`.
3. **Save:** `saveDocument` writes the resulting HTML lines to the file.

Each block type has one method that detects it and one that renders it, so a new type can be added without rewriting the others.

### Challenges

- **Order of checks:** special lines must be recognized before they are treated as ordinary paragraph text.
- **Multi-line blocks:** consecutive list, quote and paragraph lines must be grouped into one element.
- **Unmatched markers:** a lone `*`, `` ` `` or `[` must stay as plain text.
- **`**` and `*`:** the double asterisk has to be checked first.
- **Special characters:** `<`, `>` and `&` must be escaped so they are not read as HTML.

### Possible improvements

- Add numbered and nested lists, tables and images.
- Support nested inline formatting, such as italic inside bold or formatting inside a link title.
- Replace `source.remove(position)` with a line index. Removing from an `ArrayList` shifts the remaining elements, which can take O(n²) time on large files.
- Validate link schemes, for example to reject `javascript:` URLs.
- Add automated tests that compare the output with expected HTML.
- Accept input and output paths as command-line arguments.

## Algorithms and Data Structures

### Algorithms

- **Line-by-line block parsing:** the type of the current line decides which method handles it. That method consumes all the lines belonging to the block.
- **Inline scanning:** `convertInline` reads the text from left to right. On finding an opening marker, it searches forward for the closing one. If there is no valid pair, the marker is kept as text.
- **HTML escaping:** `escapeMarkup` replaces `&` first, then `<` and `>`. Double quotes in link addresses are also replaced.

Inline scanning is linear for typical text, but can reach O(m²) for a line of length m with many unmatched markers.

### Data structures

| Structure | Use |
|---|---|
| `ArrayList<String>` | Source lines, HTML lines, list items and code block lines |
| `StringBuilder` | Paragraphs, quotes and converted inline text |

## Screenshots

### Headings and text formatting

![Headings, formatting and a link](screenshots/headings-and-formatting.png)

### Lists, blockquotes and horizontal rules

![List, blockquote and horizontal rule](screenshots/lists-and-quotes.png)

### Code blocks and special characters

![Code block with escaped characters](screenshots/code-blocks.png)

## Project Structure

```text
project/
├── src/
│   └── Code.java
└── tests/
    ├── test_01/
    │   ├── input.md
    │   └── output.html
    ├── ...
    └── test_10/
        ├── input.md
        └── output.html
```

## Running the Project

Java 15 or newer is required. Run these commands from the project root, because the test paths are relative to it:

```bash
javac -encoding UTF-8 -d out src/Code.java
java -cp out Code
```
